package com.example.pocketpcworkshop.data.recognition;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.Log;
import com.example.pocketpcworkshop.domain.game.ComponentRecognition;
import com.example.pocketpcworkshop.domain.game.MarketImage;
import com.example.pocketpcworkshop.domain.repository.ComponentRecognizer;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;

/** A single worker owns decoding, preprocessing and the non-thread-safe native interpreter. */
public final class TfliteComponentRecognizer implements ComponentRecognizer, AutoCloseable {
    public interface ImageSource { Bitmap decode(String imageKey) throws IOException; }
    public static final int INPUT_SIZE = 160;
    private final AssetManager assets;
    private final ImageSource images;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Interpreter interpreter;
    private List<String> labels;
    public TfliteComponentRecognizer(AssetManager assets, ImageSource images) {
        this.assets = assets; this.images = images;
    }
    @Override public void recognize(MarketImage image, Callback callback) {
        worker.execute(() -> {
            ComponentRecognition result;
            try {
                prepare();
                // The key only opens the bitmap. Model input contains RGB pixels and no ID/name/rank.
                Bitmap bitmap = images.decode(image.getKey());
                if (bitmap == null) throw new IOException("Missing marketplace photo");
                ByteBuffer input;
                try { input = pixels(bitmap); } finally { bitmap.recycle(); }
                float[][] output = new float[1][labels.size()];
                interpreter.run(input,output);
                int best = -1; float first = -1, second = -1;
                for (int i=0;i<output[0].length;i++) {
                    float score = output[0][i];
                    if (!Float.isFinite(score) || score < 0 || score > 1) throw new IOException("Invalid model score");
                    if (score > first) { second = first; first = score; best = i; }
                    else if (score > second) second = score;
                }
                if (best < 0) throw new IOException("No classification result");
                result = new ComponentRecognition(labels.get(best),first,first-Math.max(0,second));
            } catch (Exception | LinkageError failure) {
                Log.e("ComponentRecognition","Unable to run TensorFlow Lite",failure);
                callback.onFailure(); return;
            }
            callback.onRecognized(result);
        });
    }
    private void prepare() throws IOException {
        if (interpreter != null) return;
        List<String> loadedLabels = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                assets.open("ml/catalog_labels.txt"),StandardCharsets.UTF_8))) {
            String line;
            while ((line=reader.readLine()) != null) {
                if (line.trim().isEmpty()) throw new IOException("Empty model label");
                loadedLabels.add(line.trim());
            }
        }
        if (loadedLabels.size() != 180 || new HashSet<>(loadedLabels).size() != loadedLabels.size())
            throw new IOException("Invalid catalog labels");
        ByteBuffer model;
        try (AssetFileDescriptor descriptor = assets.openFd("ml/catalog_classifier.tflite");
             FileInputStream input = new FileInputStream(descriptor.getFileDescriptor())) {
            model = input.getChannel().map(FileChannel.MapMode.READ_ONLY,descriptor.getStartOffset(),descriptor.getDeclaredLength());
        }
        Interpreter created = new Interpreter(model,new Interpreter.Options().setNumThreads(2));
        int[] in = created.getInputTensor(0).shape(), out = created.getOutputTensor(0).shape();
        if (!java.util.Arrays.equals(in,new int[]{1,INPUT_SIZE,INPUT_SIZE,3})
                || !java.util.Arrays.equals(out,new int[]{1,loadedLabels.size()})
                || created.getInputTensor(0).dataType() != DataType.FLOAT32
                || created.getOutputTensor(0).dataType() != DataType.FLOAT32) {
            created.close(); throw new IOException("Unexpected model tensor shape/type");
        }
        labels = loadedLabels; interpreter = created;
    }
    public static ByteBuffer pixels(Bitmap source) {
        Bitmap square = Bitmap.createBitmap(INPUT_SIZE,INPUT_SIZE,Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(square); canvas.drawColor(Color.WHITE);
            float scale = INPUT_SIZE/(float)Math.max(source.getWidth(),source.getHeight());
            int width = Math.max(1,(int)(source.getWidth()*scale));
            int height = Math.max(1,(int)(source.getHeight()*scale));
            int left = (INPUT_SIZE-width)/2, top = (INPUT_SIZE-height)/2;
            canvas.drawBitmap(source,null,new Rect(left,top,left+width,top+height),new Paint(Paint.FILTER_BITMAP_FLAG));
            int[] rgb = new int[INPUT_SIZE*INPUT_SIZE];
            square.getPixels(rgb,0,INPUT_SIZE,0,0,INPUT_SIZE,INPUT_SIZE);
            ByteBuffer input = ByteBuffer.allocateDirect(rgb.length*3*Float.BYTES).order(ByteOrder.nativeOrder());
            for (int pixel:rgb) {
                input.putFloat(((pixel>>16)&255)/127.5f-1f);
                input.putFloat(((pixel>>8)&255)/127.5f-1f);
                input.putFloat((pixel&255)/127.5f-1f);
            }
            input.rewind(); return input;
        } finally { square.recycle(); }
    }
    @Override public void close() {
        worker.execute(() -> { if (interpreter != null) { interpreter.close(); interpreter = null; } });
        worker.shutdown();
    }
}
