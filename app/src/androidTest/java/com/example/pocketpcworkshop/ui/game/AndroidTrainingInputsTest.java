package com.example.pocketpcworkshop.ui.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.data.recognition.TfliteComponentRecognizer;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import com.example.pocketpcworkshop.ui.catalog.ComponentImages;
import java.io.*;
import java.nio.ByteBuffer;
import java.util.zip.*;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Optional dataset export using the exact production Android decoder and preprocessing. */
@RunWith(AndroidJUnit4.class)
public class AndroidTrainingInputsTest {
    @Test public void exportCanonicalAndroidPixels() throws Exception {
        Assume.assumeTrue(Boolean.parseBoolean(InstrumentationRegistry.getArguments().getString("exportTrainingInputs","false")));
        Context context=ApplicationProvider.getApplicationContext();
        CatalogRepository catalog=((PocketPcApplication)context).getContainer().getCatalogRepository();
        String path=InstrumentationRegistry.getArguments().getString("additionalTestOutputDir");
        assertNotNull(path);File folder=new File(path);folder.mkdirs();int count=0;
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(new File(folder,"tfl-training-inputs.zip")))) {
            for(ComponentCategory category:catalog.getCategories())for(Component component:catalog.getComponents(category)) {
                Bitmap bitmap=BitmapFactory.decodeResource(context.getResources(),ComponentImages.photo(component.getId()));
                ByteBuffer input;
                try{input=TfliteComponentRecognizer.pixels(bitmap);}finally{bitmap.recycle();}
                byte[] bytes=new byte[input.remaining()];input.get(bytes);
                zip.putNextEntry(new ZipEntry(component.getId()+".f32"));zip.write(bytes);zip.closeEntry();count++;
            }
        }
        assertEquals(180,count);
    }
}
