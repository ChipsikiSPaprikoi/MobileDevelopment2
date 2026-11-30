package com.example.pocketpcworkshop.ui.game;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.IdlingRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.data.recognition.TfliteComponentRecognizer;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.repository.ComponentRecognizer;
import com.example.pocketpcworkshop.testing.*;
import com.example.pocketpcworkshop.ui.catalog.ComponentImages;
import com.example.pocketpcworkshop.ui.main.MainActivity;
import java.io.*;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class TfliteMarketplaceFlowTest {
    @Test public void pictureIsShownBeforeRealInferenceAndPurchaseBecomesAvailableOnlyAfterwards() throws Exception {
        TestPocketPcApplication app=ApplicationProvider.getApplicationContext();
        app.getAuth().reset();app.offerIndex=0;
        AtomicReference<MarketImage> image=new AtomicReference<>();
        AtomicReference<ComponentRecognizer.Callback> pending=new AtomicReference<>();
        app.setRecognizer((value,callback)->{image.set(value);pending.set(callback);});
        IdlingRegistry.getInstance().register(app.storageIdle);
        app.getAuth().setUser(new AuthUser("tfl-"+UUID.randomUUID(),"TFL Player","tfl@example.com"));
        try(TfliteComponentRecognizer real=new TfliteComponentRecognizer(app.getAssets(),
                key->BitmapFactory.decodeResource(app.getResources(),ComponentImages.photo(key)));
            ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.market_illustration)).check(matches(isDisplayed()));
            onView(withId(R.id.recognition_status)).check(matches(isDisplayed()));
            onView(withId(R.id.offer_details)).check(matches(withEffectiveVisibility(Visibility.GONE)));
            onView(withId(R.id.buy_component)).check(matches(not(isDisplayed())));
            capture(app,"image-only");assertNotNull(image.get());assertNotNull(pending.get());
            CountDownLatch finished=new CountDownLatch(1);
            real.recognize(image.get(),new ComponentRecognizer.Callback() {
                public void onRecognized(ComponentRecognition result){pending.get().onRecognized(result);finished.countDown();}
                public void onFailure(){pending.get().onFailure();finished.countDown();}
            });
            assertTrue(finished.await(30,TimeUnit.SECONDS));onIdle();
            onView(withId(R.id.recognition_status)).check(matches(withEffectiveVisibility(Visibility.GONE)));
            onView(withId(R.id.offer_name)).check(matches(withText(app.getContainer().getCatalogRepository().findComponent(image.get().getKey()).getName())));
            onView(withId(R.id.buy_component)).perform(scrollTo()).check(matches(isEnabled()));
            capture(app,"recognized");
            onView(withId(R.id.buy_component)).perform(click());
            onView(withId(R.id.purchase_success)).check(matches(isDisplayed()));
            scenario.recreate();onView(withId(R.id.purchase_success)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        } finally {
            app.setRecognizer(new ImmediateComponentRecognizer());app.getAuth().reset();
            IdlingRegistry.getInstance().unregister(app.storageIdle);
        }
    }
    private void capture(TestPocketPcApplication app,String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        Bundle arguments=InstrumentationRegistry.getArguments();
        String directory=arguments.getString("additionalTestOutputDir");
        File folder=directory==null?app.getExternalFilesDir("tfl-screenshots"):new File(directory);
        assertNotNull(folder);folder.mkdirs();
        Bitmap screenshot=InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        assertNotNull(screenshot);
        try(FileOutputStream output=new FileOutputStream(new File(folder,"tfl-"+name+".png"))) {
            screenshot.compress(Bitmap.CompressFormat.PNG,100,output);
        } finally {screenshot.recycle();}
    }
}
