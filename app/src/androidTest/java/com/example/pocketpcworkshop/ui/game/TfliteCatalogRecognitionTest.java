package com.example.pocketpcworkshop.ui.game;

import android.content.Context;
import android.graphics.BitmapFactory;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.data.recognition.TfliteComponentRecognizer;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.*;
import com.example.pocketpcworkshop.domain.usecase.game.GenerateMarketOfferUseCase;
import com.example.pocketpcworkshop.ui.catalog.ComponentImages;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class TfliteCatalogRecognitionTest {
    private ComponentRecognition recognize(TfliteComponentRecognizer recognizer,String key) throws Exception {
        CountDownLatch done=new CountDownLatch(1);AtomicReference<ComponentRecognition> result=new AtomicReference<>();
        recognizer.recognize(new MarketImage(UUID.randomUUID().toString(),key),new ComponentRecognizer.Callback() {
            public void onRecognized(ComponentRecognition value){result.set(value);done.countDown();}
            public void onFailure(){done.countDown();}
        });
        assertTrue("Inference timeout",done.await(30,TimeUnit.SECONDS));
        assertNotNull("Native TensorFlow Lite inference failed",result.get());return result.get();
    }
    @Test public void realNativeModelRecognizesAll180AndroidDecodedPhotos() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        CatalogRepository catalog=((PocketPcApplication)context).getContainer().getCatalogRepository();
        List<String> errors=new ArrayList<>();int total=0;
        try(TfliteComponentRecognizer recognizer=new TfliteComponentRecognizer(context.getAssets(),
                key->BitmapFactory.decodeResource(context.getResources(),ComponentImages.photo(key)))) {
            for(ComponentCategory category:catalog.getCategories())for(Component component:catalog.getComponents(category)) {
                ComponentRecognition prediction=recognize(recognizer,component.getId());total++;
                if(!component.getId().equals(prediction.componentId)
                        ||prediction.confidence<GenerateMarketOfferUseCase.MIN_CONFIDENCE
                        ||prediction.margin<GenerateMarketOfferUseCase.MIN_MARGIN)
                    errors.add(component.getId()+" -> "+prediction.componentId+" score="+prediction.confidence+" margin="+prediction.margin);
            }
        }
        assertEquals(180,total);assertTrue(errors.toString(),errors.isEmpty());
    }
    @Test public void predictionComesFromPixelsEvenWhenTheInputKeyHasNoCatalogId() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        try(TfliteComponentRecognizer recognizer=new TfliteComponentRecognizer(context.getAssets(),
                ignored->BitmapFactory.decodeResource(context.getResources(),ComponentImages.photo("amd-ryzen-3-4100")))) {
            assertEquals("amd-ryzen-3-4100",recognize(recognizer,"unrelated-image-token").componentId);
        }
    }
}
