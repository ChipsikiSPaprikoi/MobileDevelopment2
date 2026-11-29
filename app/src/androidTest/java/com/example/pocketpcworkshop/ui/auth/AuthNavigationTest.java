package com.example.pocketpcworkshop.ui.auth;

import android.graphics.Bitmap;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.fragment.NavHostFragment;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.testing.FakeAuthRepository;
import com.example.pocketpcworkshop.testing.TestPocketPcApplication;
import com.example.pocketpcworkshop.ui.main.MainActivity;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import java.io.FileOutputStream;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.allOf;

@RunWith(AndroidJUnit4.class)
public class AuthNavigationTest {
    private FakeAuthRepository auth;
    @Before public void prepare() {
        auth = ((TestPocketPcApplication) ApplicationProvider.getApplicationContext()).getAuth();
        auth.reset();
    }
    @After public void clear() { auth.reset(); }

    @Test public void registrationOpensFiveEmptySectionsProfileCatalogAndLogout() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_registration)).perform(click());
            enter(R.id.username_input, "BuilderOne");
            enter(R.id.email_input, "new@example.com");
            enter(R.id.password_input, "secure123");
            enter(R.id.repeat_password_input, "secure123");
            submit();
            onView(withId(R.id.player_login)).check(matches(withText("BuilderOne")));
            int[] destinations = {R.id.market_fragment, R.id.inventory_fragment, R.id.assembly_fragment, R.id.orders_fragment, R.id.builds_fragment};
            int[] headings = {R.string.marketplace, R.string.my_components, R.string.pc_assembly, R.string.orders, R.string.my_builds};
            int[] labels = {R.string.nav_market, R.string.nav_parts, R.string.nav_assembly, R.string.nav_orders, R.string.nav_builds};
            String[] captures = {"market", "inventory", "assembly", "orders", "builds"};
            for (int i = 0; i < destinations.length; i++) {
                onView(withId(destinations[i])).perform(click());
                onView(withId(R.id.section_title)).check(matches(withText(headings[i])));
                capture(captures[i]);
                onView(allOf(withText(labels[i]), isDescendantOfA(withId(destinations[i])),
                        withEffectiveVisibility(Visibility.VISIBLE))).check(matches(isCompletelyDisplayed()));
            }
            onView(withId(R.id.player_header)).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText(R.string.progress_and_account)));
            onView(withText(R.string.next_level)).check(matches(isDisplayed()));
            onView(withId(R.id.player_login)).check(matches(withText("BuilderOne")));
            capture("profile");
            onView(withId(R.id.profile_catalog)).perform(scrollTo(), click());
            onView(withId(R.id.screen_title)).check(matches(withText("Каталог")));
            onView(withText("Процессоры")).perform(click());
            onView(withText("AMD Ryzen 5 5600")).perform(click());
            onView(withId(R.id.component_name)).check(matches(withText("AMD Ryzen 5 5600")));
            pressBack(); pressBack(); pressBack();
            onView(withId(R.id.screen_title)).check(matches(withText(R.string.progress_and_account)));
            onView(withId(R.id.sign_out)).perform(scrollTo(), click());
            onView(withId(R.id.screen_title)).check(matches(withText(R.string.login_header)));
            assertEquals(1, auth.signOutCalls);
            assertNull(auth.getCurrentUser());
            capture("logged-out");
            pressBackUnconditionally();
            assertClosed(scenario);
        }
    }

    @Test public void signInRestoresSessionSelectedTabAndProfileAfterRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            signIn();
            onView(withId(R.id.player_login)).check(matches(withText("Assembler")));
            onView(withId(R.id.orders_fragment)).perform(click());
            scenario.recreate();
            onView(withId(R.id.section_title)).check(matches(withText(R.string.orders)));
            onView(withId(R.id.player_login)).check(matches(withText("Assembler")));
            onView(withId(R.id.player_header)).perform(click());
            scenario.recreate();
            onView(withId(R.id.screen_title)).check(matches(withText(R.string.progress_and_account)));
            onView(withId(R.id.player_login)).check(matches(withText("Assembler")));
            pressBack();
            onView(withId(R.id.section_title)).check(matches(withText(R.string.orders)));
        }
        try (ActivityScenario<MainActivity> restored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.section_title)).check(matches(withText(R.string.marketplace)));
            onView(withId(R.id.player_login)).check(matches(withText("Assembler")));
        }
    }

    @Test public void disconnectedFirebaseAndInvalidInputNeverOpenPrivateSections() {
        auth.configured = false;
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_login)).perform(click());
            enter(R.id.email_input, "invalid");
            enter(R.id.password_input, "secure123");
            submit();
            onView(withId(R.id.auth_error)).check(matches(withText(R.string.auth_invalid_email)));
            assertEquals(0, auth.signInCalls);
            enter(R.id.email_input, "test@example.com");
            submit();
            onView(withId(R.id.auth_error)).check(matches(withText(R.string.auth_not_configured)));
            onView(withId(R.id.submit_auth)).check(matches(isEnabled()));
            assertNull(auth.getCurrentUser());
            pressBack();
            onView(withId(R.id.open_catalog)).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText("Каталог")));
        }
    }

    @Test public void sessionLossFromCatalogClearsTheEntirePrivateHistory() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            signIn();
            onView(withId(R.id.player_header)).perform(click());
            onView(withId(R.id.profile_catalog)).perform(scrollTo(), click());
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> auth.setUser(null));
            onView(withId(R.id.screen_title)).check(matches(withText(R.string.login_header)));
            pressBackUnconditionally();
            assertClosed(scenario);
        }
    }

    @Test public void pendingSignInSurvivesRecreationWithoutRepeatingTheRequest() {
        auth.defer = true;
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_login)).perform(click());
            enter(R.id.email_input, "test@example.com");
            enter(R.id.password_input, "secure123");
            submit();
            scenario.recreate();
            onView(withId(R.id.auth_progress)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
            onView(withId(R.id.submit_auth)).check(matches(not(isEnabled())));
            assertEquals(1, auth.signInCalls);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(auth::completePending);
            onView(withId(R.id.player_login)).check(matches(withText("Assembler")));
        }
    }

    @Test public void guestCannotEnterProfileByDirectNavigation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> ((NavHostFragment) activity.getSupportFragmentManager()
                    .findFragmentById(R.id.screen_container)).getNavController().navigate(R.id.profile_fragment));
            onView(withId(R.id.screen_title)).check(matches(withText(R.string.login_header)));
            assertNull(auth.getCurrentUser());
        }
    }

    private static void enter(int id, String text) { onView(withId(id)).perform(scrollTo(), replaceText(text)); }
    private static void assertClosed(ActivityScenario<MainActivity> scenario) {
        long deadline = android.os.SystemClock.uptimeMillis() + 3000;
        while (scenario.getState() != Lifecycle.State.DESTROYED && android.os.SystemClock.uptimeMillis() < deadline) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            android.os.SystemClock.sleep(20);
        }
        assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
    }
    private static void submit() { closeSoftKeyboard(); onView(withId(R.id.submit_auth)).perform(scrollTo(), click()); }
    private static void signIn() {
        onView(withId(R.id.open_login)).perform(click());
        enter(R.id.email_input, "test@example.com");
        enter(R.id.password_input, "secure123");
        submit();
    }
    private static void capture(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        android.os.SystemClock.sleep(500); // Capture the settled ripple/selection animation, not a pressed frame.
        File folder = ApplicationProvider.getApplicationContext().getExternalFilesDir("auth-screenshots");
        assertNotNull(folder);
        Bitmap screenshot = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        assertNotNull(screenshot);
        try (FileOutputStream output = new FileOutputStream(new File(folder, name + ".png"))) {
            screenshot.compress(Bitmap.CompressFormat.PNG, 100, output);
        } finally { screenshot.recycle(); }
    }
}
