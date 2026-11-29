package com.example.pocketpcworkshop.ui.orders;

import android.graphics.Bitmap;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.*;
import androidx.test.espresso.IdlingRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.data.game.InventoryEntity;
import com.example.pocketpcworkshop.data.orders.CatalogOrderTemplates;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase;
import com.example.pocketpcworkshop.testing.TestPocketPcApplication;
import com.example.pocketpcworkshop.ui.assembly.AssemblyPresentation;
import com.example.pocketpcworkshop.ui.game.*;
import com.example.pocketpcworkshop.ui.main.MainActivity;
import java.util.*;
import java.io.*;
import org.junit.*;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class OrdersNavigationTest {
    private TestPocketPcApplication app;private String uid;
    @Before public void prepare() {
        app=ApplicationProvider.getApplicationContext();app.getAuth().reset();app.offerIndex=0;
        IdlingRegistry.getInstance().register(app.storageIdle);uid="orders-ui-"+UUID.randomUUID();app.getAuth().setUser(user(uid));
    }
    private AuthUser user(String id) { return new AuthUser(id,"Builder",id+"@example.com"); }
    @After public void clear() { app.getAuth().reset();IdlingRegistry.getInstance().unregister(app.storageIdle); }
    private Map<ComponentCategory,OwnedComponent> seed() {
        app.getGameDatabase().players().load(uid);Map<ComponentCategory,OwnedComponent> items=new EnumMap<>(ComponentCategory.class);
        CatalogOrderTemplates.create(app.getContainer().getCatalogRepository()).get(0).getParts().forEach((slot,part)->{
            String id=UUID.randomUUID().toString();assertNotNull(app.getGameDatabase().players().buy(new InventoryEntity(uid,id,part.getId(),100,1),part.getRank()));items.put(slot,new OwnedComponent(id,part,100,1));
        });return items;
    }
    private PlayerGameState state(ActivityScenario<MainActivity> scenario) {
        onIdle();PlayerGameState[] result={null};scenario.onActivity(a->result[0]=new ViewModelProvider(a,app.getContainer().getPlayerGameViewModelFactory()).get(PlayerGameViewModel.class).getState().getValue());return result[0];
    }
    @Test public void existingBuildSaleUpdatesRewardsHistoryUnlockAndProfileAcrossRecreation() throws Exception {
        Map<ComponentCategory,OwnedComponent> parts=seed();app.getGameDatabase().players().saveBuild(BuildToSave.create("ready",uid,parts,new CheckBuildUseCase()));
        app.getGameDatabase().getOpenHelper().getWritableDatabase().execSQL("UPDATE player_accounts SET experience=940 WHERE ownerId=?",new Object[]{uid});
        long before,payout;
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.player_header)).perform(click());onView(withId(R.id.profile_level)).check(matches(withText("04")));
            onView(withId(R.id.profile_rank)).check(matches(withText("Ранг C")));
            onView(withId(R.id.profile_unlocks)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));capture("profile-next-rank");androidx.test.espresso.Espresso.pressBack();awaitShell(scenario);
            onView(withId(R.id.orders_fragment)).perform(click());onView(withId(R.id.orders_list)).check((v,e)->assertEquals(3,((RecyclerView)v).getAdapter().getItemCount()));capture("orders-available");
            PlayerGameState initial=state(scenario);CustomerOrder order=initial.player.getOrders().get(0);before=initial.player.getBalance();payout=SalePrice.forMarketValue(initial.player.findBuild("ready").getMarketValue());
            onView(withText(OrderPresentation.name(app,order))).perform(click());onView(withId(R.id.order_sell)).check(matches(not(isEnabled())));capture("order-empty");
            onView(withId(R.id.order_build_field)).perform(scrollTo(),click());onView(withText("Сборка № 01")).perform(click());
            onView(withId(R.id.order_validation_title)).perform(scrollTo()).check(matches(withText(R.string.order_valid)));onView(withId(R.id.order_sell)).check(matches(isEnabled()));capture("order-valid");
            scenario.recreate();onView(withId(R.id.order_sell)).check(matches(isEnabled()));
            onView(withId(R.id.order_remove_build)).perform(scrollTo(),click());onView(withId(R.id.order_build_name)).check(matches(withText(R.string.order_choose_build)));onView(withId(R.id.order_sell)).check(matches(not(isEnabled())));
            onView(withId(R.id.order_build_field)).perform(scrollTo(),click());onView(withText("Сборка № 01")).perform(click());onView(withId(R.id.order_sell)).perform(click());
            onView(withId(R.id.sale_coins)).check(matches(withText(app.getString(R.string.sale_coins,GamePresentation.coins(payout)))));capture("sale-success");
            assertEquals(before+payout,state(scenario).player.getBalance());assertEquals(1000,state(scenario).player.getProgress().getTotalExperience());assertTrue(state(scenario).player.getBuilds().isEmpty());
            assertEquals(3,state(scenario).player.getOrders().stream().filter(o->!o.isCompleted()).count());assertTrue(state(scenario).player.getOrders().stream().anyMatch(o->!o.isCompleted() && o.getRequirements().getMinimumRank()==Rank.B));
            scenario.recreate();onView(withId(R.id.sale_exp)).check(matches(withText("+60 EXP")));onView(withId(R.id.sale_profile)).perform(scrollTo(),click());
            onView(withId(R.id.profile_level)).check(matches(withText("05")));
            onView(withId(R.id.profile_rank)).check(matches(withText("Ранг B")));onView(withId(R.id.profile_unlocks)).check(matches(withEffectiveVisibility(Visibility.GONE)));capture("profile-new-level");
            androidx.test.espresso.Espresso.pressBack();onView(withId(R.id.sale_orders)).perform(scrollTo(),click());awaitShell(scenario);
            onView(withId(R.id.orders_completed)).perform(click());capture("orders-history");onView(withText(OrderPresentation.name(app,order))).perform(click());
            onView(withId(R.id.order_sell)).check(matches(withEffectiveVisibility(Visibility.GONE)));scenario.recreate();assertEquals(before+payout,state(scenario).player.getBalance());
        }
        try(ActivityScenario<MainActivity> reopened=ActivityScenario.launch(MainActivity.class)) { assertEquals(before+payout,state(reopened).player.getBalance());assertEquals(5,state(reopened).player.getProgress().getLevel()); }
    }
    @Test public void buildForOrderIsAutomaticallyInsertedAndInvalidRequirementsKeepSaleDisabled() throws Exception {
        Map<ComponentCategory,OwnedComponent> parts=seed();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            CustomerOrder order=state(scenario).player.getOrders().get(0);
            app.getGameDatabase().getOpenHelper().getWritableDatabase().execSQL("UPDATE customer_orders SET minimumRamGb=128 WHERE orderId=?",new Object[]{order.getId()});
            scenario.onActivity(a->new ViewModelProvider(a,app.getContainer().getPlayerGameViewModelFactory()).get(PlayerGameViewModel.class).reload());onIdle();
            onView(withId(R.id.orders_fragment)).perform(click());onView(withText(OrderPresentation.name(app,order))).perform(click());onView(withId(R.id.order_assemble)).perform(click());
            onView(withId(R.id.order_assembly_context)).check(matches(isDisplayed()));capture("order-assembly");
            for(ComponentCategory slot:ComponentCategory.values()) {
                onView(withId(AssemblyPresentation.slotId(slot))).perform(scrollTo(),click());onView(withText(parts.get(slot).getComponent().getName())).perform(click());
            }
            onView(withId(R.id.finish_assembly)).perform(click());onView(withId(R.id.order_build_name)).perform(scrollTo()).check(matches(withText("Сборка № 01")));
            onView(withId(R.id.order_validation_title)).perform(scrollTo()).check(matches(withText(R.string.order_invalid)));onView(withId(R.id.order_sell)).check(matches(not(isEnabled())));capture("order-invalid");
            assertEquals(1,state(scenario).player.getBuilds().size());assertTrue(state(scenario).player.getInventory().isEmpty());scenario.recreate();
            onView(withId(R.id.order_remove_build)).perform(scrollTo(),click());onView(withId(R.id.order_sell)).check(matches(not(isEnabled())));assertEquals(1,state(scenario).player.getBuilds().size());
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->app.getAuth().setUser(user("other-"+UUID.randomUUID())));onIdle();onView(withId(R.id.order_missing)).check(matches(isDisplayed()));
            assertEquals(0,state(scenario).player.getProgress().getTotalExperience());assertEquals(300000,state(scenario).player.getBalance());assertTrue(state(scenario).orders.selections.isEmpty());
        }
    }
@Test public void modifierRewardIsDisplayedAndPaidAndUpdatesThePlayerRank() throws Exception {
    Map<ComponentCategory,OwnedComponent> parts = seed();
    app.getGameDatabase().players().saveBuild(BuildToSave.create("bonus-pc",uid,parts,new CheckBuildUseCase()));
    app.getGameDatabase().getOpenHelper().getWritableDatabase().execSQL(
            "UPDATE player_accounts SET experience=930 WHERE ownerId=?",new Object[]{uid});
    try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
        CustomerOrder order = state(scenario).player.getOrders().get(1); // Rank C, RAM >= 8 GB.
        assertEquals(90,order.getExperienceReward());
        onView(withId(R.id.orders_fragment)).perform(click());
        onView(withText(OrderPresentation.name(app,order))).perform(click());
        onView(withId(R.id.order_reward_exp)).check(matches(withText("+90 EXP")));
        onView(withId(R.id.order_build_field)).perform(scrollTo(),click());
        onView(withText("Сборка № 01")).perform(click());
        onView(withId(R.id.order_sell)).perform(click());
        onView(withId(R.id.sale_exp)).check(matches(withText("+90 EXP")));
        assertEquals(1020,state(scenario).player.getProgress().getTotalExperience());
        onView(withId(R.id.sale_profile)).perform(scrollTo(),click());
        onView(withId(R.id.profile_rank)).check(matches(withText("Ранг B")));
        onView(withId(R.id.profile_level)).check(matches(withText("05")));
        capture("profile-current-rank");
    }
}
private void awaitShell(ActivityScenario<MainActivity> scenario) {
        long deadline=android.os.SystemClock.uptimeMillis()+3000;boolean[] ready={false};
        while(!ready[0] && android.os.SystemClock.uptimeMillis()<deadline) {
            scenario.onActivity(activity->{androidx.navigation.fragment.NavHostFragment root=(androidx.navigation.fragment.NavHostFragment)activity.getSupportFragmentManager().findFragmentById(R.id.screen_container);androidx.navigation.NavBackStackEntry entry=root.getNavController().getCurrentBackStackEntry();ready[0]=entry!=null && entry.getDestination().getId()==R.id.player_shell_fragment && entry.getLifecycle().getCurrentState()==androidx.lifecycle.Lifecycle.State.RESUMED;});
            if(!ready[0])android.os.SystemClock.sleep(20);
        }assertTrue(ready[0]);
    }
    private void capture(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();android.os.SystemClock.sleep(250);File folder=app.getExternalFilesDir("orders-screenshots");assertNotNull(folder);
        Bitmap image=InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();assertNotNull(image);try(FileOutputStream output=new FileOutputStream(new File(folder,name+".png"))) { image.compress(Bitmap.CompressFormat.PNG,100,output); }finally{image.recycle();}
    }
}
