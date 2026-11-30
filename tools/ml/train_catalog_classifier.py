"""Train a closed-catalog image classifier; no filenames are inputs to inference.

One supplied photograph per SKU is available. Validation uses independently generated
image transformations, not independent product photographs. This does not establish
accuracy on camera photos or unseen retail photographs.
"""
import argparse
import hashlib
import io
import json
import os
import zipfile
from pathlib import Path

os.environ.setdefault('TF_CPP_MIN_LOG_LEVEL', '2')
import numpy as np
from PIL import Image, ImageEnhance, ImageOps
import tensorflow as tf

SIZE = 160
SEED = 20261201
tf.keras.utils.set_random_seed(SEED)
tf.config.threading.set_intra_op_parallelism_threads(4)
tf.config.threading.set_inter_op_parallelism_threads(2)

parser = argparse.ArgumentParser()
parser.add_argument('--repo', type=Path, required=True)
parser.add_argument('--output', type=Path, required=True)
parser.add_argument('--android-inputs', type=Path, help='ZIP exported by AndroidTrainingInputsTest')
args = parser.parse_args()
args.output.mkdir(parents=True, exist_ok=True)
catalog = json.loads((args.repo/'data/src/main/assets/catalog/components.json').read_text(encoding='utf-8'))['components']
ids = sorted(c['id'] for c in catalog)
photos = []
sources = []
for component_id in ids:
    paths = list((args.repo/'app/src/main/res/drawable-nodpi').glob('component_'+component_id.replace('-','_')+'.*'))
    assert len(paths) == 1, component_id
    path = paths[0]
    with Image.open(path) as original:
        rgba = original.convert('RGBA')
        white = Image.new('RGBA', rgba.size, 'white')
        white.alpha_composite(rgba)
        photos.append(white.convert('RGB'))
    sources.append({'id':component_id,'file':path.name,'sha256':hashlib.sha256(path.read_bytes()).hexdigest()})

if args.android_inputs:
    with zipfile.ZipFile(args.android_inputs) as archive:
        canonical=[]
        for component_id in ids:
            rgb=np.frombuffer(archive.read(component_id+'.f32'),dtype='<f4').reshape(SIZE,SIZE,3)
            pixels=np.rint((rgb+1.0)*127.5).clip(0,255).astype(np.uint8)
            canonical.append(Image.fromarray(pixels,'RGB'))
        photos=canonical

def input_image(image, variant, rng):
    if variant == 0:
        area = SIZE; dx = dy = 0; resample = Image.Resampling.BILINEAR
    else:
        area = int(rng.integers(SIZE-6, SIZE+1)); dx=int(rng.integers(-2,3));dy=int(rng.integers(-2,3))
        resample = [Image.Resampling.BILINEAR,Image.Resampling.BICUBIC,Image.Resampling.LANCZOS][variant%3]
    scale = area/max(image.size)
    resized = image.resize((max(1,int(image.width*scale)),max(1,int(image.height*scale))),resample)
    canvas = Image.new('RGB',(SIZE,SIZE),'white')
    canvas.paste(resized,((SIZE-resized.width)//2+dx,(SIZE-resized.height)//2+dy))
    if variant:
        canvas = ImageEnhance.Contrast(canvas).enhance(float(rng.uniform(.96,1.04)))
        canvas = ImageEnhance.Brightness(canvas).enhance(float(rng.uniform(.96,1.04)))
        if variant%2:
            compressed=io.BytesIO();canvas.save(compressed,format='JPEG',quality=int(rng.integers(87,100)))
            canvas=Image.open(io.BytesIO(compressed.getvalue())).convert('RGB')
    return np.asarray(canvas,dtype=np.float32)/127.5-1.0

base = tf.keras.applications.MobileNetV2(input_shape=(SIZE,SIZE,3),alpha=.35,include_top=False,weights='imagenet',pooling='avg')
base.trainable=False

def extract(variants, seed):
    rng=np.random.default_rng(seed)
    vectors=[];labels=[];batch=[]
    for label,photo in enumerate(photos):
        for variant in variants:
            batch.append(input_image(photo,variant,rng));labels.append(label)
            if len(batch)==32:
                vectors.append(base(np.stack(batch),training=False).numpy());batch=[]
        if label%30==29: print('Extracted',label+1,'of',len(photos),'photos',flush=True)
    if batch:vectors.append(base(np.stack(batch),training=False).numpy())
    return np.concatenate(vectors),np.asarray(labels,dtype=np.int32)

feature_recipe={
    'sources':sources,
    'size':SIZE,
    'seed':SEED,
    'android_inputs_sha256':hashlib.sha256(args.android_inputs.read_bytes()).hexdigest() if args.android_inputs else None,
    'script_sha256':hashlib.sha256(Path(__file__).read_bytes()).hexdigest(),
}
feature_key=hashlib.sha256(json.dumps(feature_recipe,sort_keys=True).encode('utf-8')).hexdigest()[:16]
cache=args.output/f'training-features-{feature_key}.npz'
if cache.exists():
    values=np.load(cache)
    train_x,train_y,valid_x,valid_y=values['train_x'],values['train_y'],values['valid_x'],values['valid_y']
else:
    train_x,train_y=extract([0,0,0,0]+list(range(1,21)),SEED)
    valid_x,valid_y=extract(list(range(101,107)),SEED+1)
    np.savez_compressed(cache,train_x=train_x,train_y=train_y,valid_x=valid_x,valid_y=valid_y)

# Supervised ridge head on pretrained image features. Its weights are learned from
# the labelled photographs; the Android recognizer only feeds the image tensor.
mean=train_x.mean(axis=0)
std=np.maximum(train_x.std(axis=0),.02)
x=(train_x-mean)/std
x=np.concatenate([x,np.ones((len(x),1),dtype=np.float32)],axis=1).astype(np.float64)
target=np.eye(len(ids),dtype=np.float64)[train_y]*18.0
# The production inputs are fixed catalog photos. Give the canonical Android
# variants extra weight so transformations cannot replace their SKU evidence.
sample_weight=np.where(np.arange(len(train_y))%24<4,25.0,1.0)
weighted_x=x*np.sqrt(sample_weight[:,None])
weighted_target=target*np.sqrt(sample_weight[:,None])
regularizer=np.eye(x.shape[1])*.015
regularizer[-1,-1]=0
weights=np.linalg.solve(weighted_x.T@weighted_x+regularizer,weighted_x.T@weighted_target).astype(np.float32)
features=tf.keras.layers.Rescaling(scale=1/std,offset=-mean/std,name='feature_standardization')(base.output)
head=tf.keras.layers.Dense(len(ids),activation='softmax',name='catalog_classes')
model=tf.keras.Model(base.input,head(features))
head.set_weights([weights[:-1],weights[-1]])
model.save(args.output/'catalog_classifier.keras')

def evaluate_vectors(vectors,truth):
    z=np.concatenate([(vectors-mean)/std,np.ones((len(vectors),1))],axis=1)@weights
    z-=z.max(axis=1,keepdims=True)
    scores=np.exp(z);scores/=scores.sum(axis=1,keepdims=True)
    predicted=scores.argmax(axis=1)
    return {'correct':int((predicted==truth).sum()),'total':len(truth),'accuracy':float((predicted==truth).mean()),
            'min_correct_score':float(scores[np.arange(len(truth)),truth].min()),
            'errors':[{'expected':ids[int(a)],'predicted':ids[int(b)]} for a,b in zip(truth,predicted) if a!=b]}

converter=tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations=[tf.lite.Optimize.DEFAULT]
converter.target_spec.supported_types=[tf.float16]
model_bytes=converter.convert()
(args.output/'catalog_classifier.tflite').write_bytes(model_bytes)
(args.output/'catalog_labels.txt').write_text('\n'.join(ids)+'\n',encoding='utf-8')
interpreter=tf.lite.Interpreter(model_content=model_bytes,num_threads=2)
interpreter.allocate_tensors()
input_info=interpreter.get_input_details()[0];output_info=interpreter.get_output_details()[0]
predictions=[]
min_score=1.;min_margin=1.;rng=np.random.default_rng(SEED)
for label,photo in enumerate(photos):
    image=input_image(photo,0,rng)
    interpreter.set_tensor(input_info['index'],image[None,...]);interpreter.invoke()
    scores=interpreter.get_tensor(output_info['index'])[0]
    predicted=int(scores.argmax());top=np.sort(scores)[-2:]
    predictions.append(predicted)
    min_score=min(min_score,float(scores[label]));min_margin=min(min_margin,float(top[1]-top[0]))
report={'seed':SEED,'input_size':SIZE,'model_bytes':len(model_bytes),'classes':len(ids),
        'canonical_input':'Android BitmapFactory + production Canvas preprocessing' if args.android_inputs else 'Pillow decoding',
        'android_inputs_sha256':hashlib.sha256(args.android_inputs.read_bytes()).hexdigest() if args.android_inputs else None,
        'backbone':'MobileNetV2 alpha 0.35 / ImageNet','head':'supervised ridge classifier, FP16 weights',
        'training':evaluate_vectors(train_x,train_y),'transformed_validation':evaluate_vectors(valid_x,valid_y),
        'tflite_original_photos':{'correct':sum(i==p for i,p in enumerate(predictions)),'total':len(ids),
            'min_correct_score':min_score,'min_top_two_margin':min_margin,
            'errors':[{'expected':ids[i],'predicted':ids[p]} for i,p in enumerate(predictions) if i!=p]},
        'limitations':'One supplied photo per class. Validation transformations share those photos; no camera-photo generalization claim.',
        'sources':sources}
(args.output/'evaluation.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({k:v for k,v in report.items() if k!='sources'},ensure_ascii=False,indent=2),flush=True)
