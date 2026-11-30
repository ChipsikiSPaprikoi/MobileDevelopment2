package com.example.pocketpcworkshop.ui.game;
import android.graphics.Bitmap;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.*;
import androidx.test.espresso.IdlingRegistry;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.testing.*;
import com.example.pocketpcworkshop.ui.main.MainActivity;
import org.junit.*;
import org.junit.runner.RunWith;
import java.io.*;
import java.util.UUID;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeDown;
import static androidx.test.espresso.action.ViewActions.swipeUp;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class MarketplaceNavigationTest {
    private TestPocketPcApplication app;
    private String a, b;
    @Before public void prepare() {
        app = ApplicationProvider.getApplicationContext(); app.getAuth().reset(); app.offerIndex = 0;
        IdlingRegistry.getInstance().register(app.storageIdle);
        a = "a-"+UUID.randomUUID(); b = "b-"+UUID.randomUUID();
        app.getAuth().setUser(user(a));
    }
    @After public void clear() { app.getAuth().reset(); IdlingRegistry.getInstance().unregister(app.storageIdle); }
    @Test public void purchaseSwipeInventoryDetailsProfileAndRecreation() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.offer_name)).check(matches(isDisplayed()));
            onView(withId(R.id.player_coins)).check(matches(withText("● 300 000")));
            PlayerGameState initial = state(scenario);
            String name = initial.offer.getComponent().getName();
            long remaining = 300000-initial.offer.getPrice();
            capture("market");
            onView(withId(R.id.buy_component)).perform(scrollTo(), click());
            onView(withId(R.id.purchase_success)).check(matches(isDisplayed()));
            onView(withId(R.id.player_coins)).check(matches(withText("● "+GamePresentation.coins(remaining))));
            capture("purchased");
            scenario.recreate();
            onView(withId(R.id.purchase_success)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
            onView(withId(R.id.inventory_fragment)).perform(click());
            onView(withText(name)).perform(click());
            onView(withId(R.id.component_name)).check(matches(withText(name)));
            capture("inventory-detail"); pressBack();
            onView(withId(R.id.section_title)).check(matches(withText(R.string.my_components)));
            count(1); capture("inventory");
            onView(withId(R.id.player_header)).perform(click());
            onView(withId(R.id.profile_coins)).check(matches(withText(GamePresentation.coins(remaining)+" PC coin")));
            capture("profile"); pressBack();
            onView(withId(R.id.market_fragment)).perform(click());
            scrollToOfferEnd(scenario);
            onView(withId(R.id.market_swipe)).perform(swipeUp());
            awaitOfferTransition(scenario);
            PlayerGameState refreshed = state(scenario);
            assertNotEquals(initial.offer.getId(), refreshed.offer.getId());
            assertNotEquals(initial.offer.getComponent().getId(), refreshed.offer.getComponent().getId());
            assertFalse(refreshed.purchased);
            assertEquals(remaining, refreshed.player.getBalance());
            onView(withId(R.id.buy_component)).perform(scrollTo(), click());
            onView(withId(R.id.inventory_fragment)).perform(click()); count(2);
        }
        try (ActivityScenario<MainActivity> reopened = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.inventory_fragment)).perform(click()); count(2);
            assertTrue(state(reopened).player.getBalance() < 300000);
        }
    }
    @Test public void switchingAccountsLoadsIndependentBalanceAndInventory() throws Exception {
        long remaining;
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.buy_component)).perform(scrollTo(), click());
            remaining = state(scenario).player.getBalance();
            onView(withId(R.id.inventory_fragment)).perform(click()); count(1);
            switchTo(b);
            onView(withId(R.id.player_coins)).check(matches(withText("● 300 000")));
            count(0); onView(withId(R.id.inventory_empty)).check(matches(isDisplayed())); capture("empty-inventory");
            onView(withId(R.id.market_fragment)).perform(click());
            assertFalse(state(scenario).purchased);
            onView(withId(R.id.buy_component)).perform(scrollTo(), click());
            switchTo(a);
            onView(withId(R.id.player_coins)).check(matches(withText("● "+GamePresentation.coins(remaining))));
            onView(withId(R.id.inventory_fragment)).perform(click()); count(1);
            onView(withId(R.id.player_header)).perform(click());
            onView(withId(R.id.sign_out)).perform(scrollTo(), click());
            onView(withId(R.id.screen_title)).check(matches(withText(R.string.login_header)));
        }
        switchTo(a);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.player_coins)).check(matches(withText("● "+GamePresentation.coins(remaining))));
            onView(withId(R.id.inventory_fragment)).perform(click()); count(1);
        }
    }
    @Test public void insufficientFundsShowsWarningWithoutGivingAComponent() throws Exception {
        app.offerIndex = catalogIndex("msi-rtx-4090-ventus-3x-24g-oc");
        app.getGameDatabase().players().load(a);
        app.getGameDatabase().getOpenHelper().getWritableDatabase().execSQL("UPDATE player_accounts SET experience=43500,balance=0 WHERE ownerId=?",new Object[]{a});
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.market_illustration)).check(matches(isDisplayed()));
            assertTrue(state(scenario).offer.getPrice() > 0);
            onView(withId(R.id.buy_component)).perform(scrollTo(), click());
            onView(withId(R.id.market_error)).check(matches(withText(R.string.game_not_enough_coins)));
            assertEquals(0, state(scenario).player.getBalance());
            assertFalse(state(scenario).purchased);
            onView(withId(R.id.market_error)).perform(scrollTo()); capture("insufficient-funds");
            onView(withId(R.id.inventory_fragment)).perform(click()); count(0);
        }
    }
    @Test public void downwardSwipeDoesNotSkipAndShortUpwardDragReturnsTheCard() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            String original = state(scenario).offer.getId();
            onView(withId(R.id.market_swipe)).perform(swipeDown());
            awaitOfferTransition(scenario);
            assertEquals(original, state(scenario).offer.getId());
            scrollToOfferEnd(scenario);
            onView(withId(R.id.market_swipe)).perform(new androidx.test.espresso.action.GeneralSwipeAction(
                    androidx.test.espresso.action.Swipe.SLOW,
                    view -> { int[] point = new int[2]; view.getLocationOnScreen(point); return new float[]{point[0]+view.getWidth()*0.5f, point[1]+view.getHeight()*0.6f}; },
                    view -> { int[] point = new int[2]; view.getLocationOnScreen(point); return new float[]{point[0]+view.getWidth()*0.5f, point[1]+view.getHeight()*0.6f-20*view.getResources().getDisplayMetrics().density}; },
                    androidx.test.espresso.action.Press.FINGER));
            awaitOfferTransition(scenario);
            assertEquals(original, state(scenario).offer.getId());
            scenario.onActivity(activity -> {
                android.view.View card = activity.findViewById(R.id.offer_content);
                assertEquals(0f, card.getTranslationY(), 0.01f);
                assertEquals(1f, card.getAlpha(), 0.01f);
            });
            assertEquals(300000, state(scenario).player.getBalance());
        }
    }
    @Test public void longOfferScrollsBeforeUpwardSwipeSkipsIt() {
        app.offerIndex = catalogIndex("msi-rtx-4090-ventus-3x-24g-oc");
        app.getGameDatabase().players().load(a);
        app.getGameDatabase().getOpenHelper().getWritableDatabase().execSQL("UPDATE player_accounts SET experience=43500 WHERE ownerId=?",new Object[]{a});
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            String original = state(scenario).offer.getId();
            // A deliberately shorter viewport models a smaller phone, without changing emulator settings.
            scenario.onActivity(activity -> {
                android.view.View viewport = activity.findViewById(R.id.market_swipe);
                android.view.ViewGroup.LayoutParams size = viewport.getLayoutParams();
                size.height = Math.round(400 * activity.getResources().getDisplayMetrics().density);
                ((android.widget.LinearLayout.LayoutParams) size).weight = 0;
                viewport.setLayoutParams(size);
            });
            onView(withId(R.id.market_swipe)).perform(swipeUp());
            awaitOfferTransition(scenario);
            assertEquals(original, state(scenario).offer.getId());
            scrollToOfferEnd(scenario);
            onView(withId(R.id.market_swipe)).perform(swipeUp());
            awaitOfferTransition(scenario);
            assertNotEquals(original, state(scenario).offer.getId());
            scenario.recreate();
            onView(withId(R.id.offer_name)).check(matches(isDisplayed()));
            onView(withId(R.id.buy_component)).perform(scrollTo());
        }
    }
    private int catalogIndex(String id) {
        int index = 0;
        com.example.pocketpcworkshop.domain.repository.CatalogRepository catalog = app.getContainer().getCatalogRepository();
        for (com.example.pocketpcworkshop.domain.model.ComponentCategory category : catalog.getCategories()) {
            for (com.example.pocketpcworkshop.domain.model.Component part : catalog.getComponents(category)) {
                if (part.getId().equals(id)) return index;
                index++;
            }
        }
        throw new AssertionError("Missing test offer: " + id);
    }
    private void scrollToOfferEnd(ActivityScenario<MainActivity> scenario) {
        scenario.onActivity(activity -> {
            androidx.core.widget.NestedScrollView scroll = activity.findViewById(R.id.market_scroll);
            scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
        });
    }
    private void awaitOfferTransition(ActivityScenario<MainActivity> scenario) {
        long deadline = android.os.SystemClock.uptimeMillis() + 3000;
        final boolean[] busy = {true};
        while (busy[0] && android.os.SystemClock.uptimeMillis() < deadline) {
            scenario.onActivity(activity -> busy[0] = ((com.example.pocketpcworkshop.ui.market.OfferSwipeLayout)
                    activity.findViewById(R.id.market_swipe)).isTransitioning());
            if (busy[0]) android.os.SystemClock.sleep(20);
        }
        assertFalse("Offer transition did not finish", busy[0]);
        onIdle();
    }
    private static AuthUser user(String uid) { return new AuthUser(uid, "Assembler", uid+"@example.com"); }
    private void switchTo(String uid) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> app.getAuth().setUser(user(uid)));
        onIdle();
    }
    private PlayerGameState state(ActivityScenario<MainActivity> scenario) {
        onIdle(); final PlayerGameState[] result = {null};
        scenario.onActivity(activity -> result[0] = new ViewModelProvider(activity, app.getContainer().getPlayerGameViewModelFactory()).get(PlayerGameViewModel.class).getState().getValue());
        return result[0];
    }
    private static void count(int expected) {
        onView(withId(R.id.inventory_list)).check((view, error) -> { if (error != null) throw error; assertEquals(expected, ((RecyclerView) view).getAdapter().getItemCount()); });
    }
    private void capture(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync(); android.os.SystemClock.sleep(250);
        File folder = app.getExternalFilesDir("market-screenshots"); assertNotNull(folder);
        Bitmap screenshot = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot(); assertNotNull(screenshot);
        try (FileOutputStream output = new FileOutputStream(new File(folder, name+".png"))) { screenshot.compress(Bitmap.CompressFormat.PNG, 100, output); }
        finally { screenshot.recycle(); }
    }
}
