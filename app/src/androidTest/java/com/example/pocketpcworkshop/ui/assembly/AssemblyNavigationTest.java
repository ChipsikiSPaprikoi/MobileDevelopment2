package com.example.pocketpcworkshop.ui.assembly;

import android.graphics.Bitmap;
import android.view.View;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.*;
import androidx.test.espresso.IdlingRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.data.game.InventoryEntity;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.testing.TestPocketPcApplication;
import com.example.pocketpcworkshop.ui.common.adapter.OwnedComponentAdapter;
import com.example.pocketpcworkshop.ui.game.*;
import com.example.pocketpcworkshop.ui.main.MainActivity;
import org.junit.*;
import org.junit.runner.RunWith;
import java.util.*;
import java.io.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class AssemblyNavigationTest {
    private TestPocketPcApplication app;
    private String a,b;
    private static final String[] PARTS={"amd-ryzen-5-5600","msi-geforce-rtx-3060","kingston-fury-beast","msi-b550m-pro-vdh","wd-blue-sn570","corsair-cx650","deepcool-matrexx-40","deepcool-ag400","arctic-p12-pwm"};
    @Before public void prepare() {
        app=ApplicationProvider.getApplicationContext(); app.getAuth().reset(); app.offerIndex=0;
        IdlingRegistry.getInstance().register(app.storageIdle);
        a="assembly-a-"+UUID.randomUUID(); b="assembly-b-"+UUID.randomUUID();
        app.getAuth().setUser(user(a));
    }
    @After public void clear() { app.getAuth().reset(); IdlingRegistry.getInstance().unregister(app.storageIdle); }
    private AuthUser user(String uid) { return new AuthUser(uid,"Builder",uid+"@example.com"); }
    private void seed(String uid,boolean wrongCpu) {
        app.getGameDatabase().players().load(uid);
        app.getGameDatabase().getOpenHelper().getWritableDatabase().execSQL("UPDATE player_accounts SET experience=1000 WHERE ownerId=?",new Object[]{uid});
        for (String id:PARTS) purchase(uid,id);
        if (wrongCpu) purchase(uid,"intel-core-i5-12400f");
    }
    private void purchase(String uid,String id) {
        Component component=app.getContainer().getCatalogRepository().findComponent(id);
        assertNotNull(component);
        assertNotNull(app.getGameDatabase().players().buy(new InventoryEntity(uid,UUID.randomUUID().toString(),id,component.getMarketPrice(),System.currentTimeMillis()),component.getRank()));
    }
    private void choose(ComponentCategory slot,String id) {
        onView(withId(AssemblyPresentation.slotId(slot))).perform(scrollTo(),click());
        onView(withId(R.id.picker_list)).check((view,error) -> {
            if (error!=null) throw error;
            for (OwnedComponent item:((OwnedComponentAdapter)((RecyclerView)view).getAdapter()).getCurrentList()) assertEquals(slot,item.getComponent().getCategory());
        });
        onView(withText(app.getContainer().getCatalogRepository().findComponent(id).getName())).perform(click());
    }
    private void chooseAll(boolean wrongCpu) {
        for (int i=0;i<PARTS.length;i++) choose(ComponentCategory.values()[i],i==0 && wrongCpu?"intel-core-i5-12400f":PARTS[i]);
    }
    @Test public void emptyInventoryShowsEmptyPickerAndCannotCompleteBuild() throws Exception {
        try (ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.assembly_fragment)).perform(click());
            onView(withId(R.id.assembly_count)).check(matches(withText("0 / 9")));
            onView(withId(R.id.finish_assembly)).check(matches(not(isEnabled()))); capture("assembly-empty");
            onView(withId(R.id.slot_cpu)).perform(scrollTo(),click());
            onView(withId(R.id.picker_empty)).check(matches(isDisplayed()));
            scenario.recreate(); onView(withId(R.id.screen_title)).check(matches(withText(R.string.pick_cpu)));
            pressBack(); onView(withId(R.id.assembly_count)).check(matches(withText("0 / 9")));
        }
    }
    @Test public void wrongSocketCanBeReplacedThenBuildMovesPartsAndSurvivesReopening() throws Exception {
        seed(a,true); long balance;
        try (ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            balance=state(scenario).player.getBalance();
            onView(withId(R.id.assembly_fragment)).perform(click()); chooseAll(true);
            onView(withId(R.id.assembly_count)).check(matches(withText("9 / 9")));
            onView(withId(R.id.assembly_status_title)).check(matches(withText(R.string.issue_socket_title)));
            onView(withId(R.id.finish_assembly)).check(matches(withText(R.string.replace_cpu))); capture("assembly-incompatible");
            onView(withId(R.id.finish_assembly)).perform(click());
            capture("component-picker");
            onView(withText("AMD Ryzen 5 5600")).perform(click());
            onView(withId(R.id.assembly_status_title)).check(matches(withText(R.string.assembly_compatible)));
            onView(withId(R.id.finish_assembly)).check(matches(isEnabled())); capture("assembly-compatible");
            scenario.recreate(); onView(withId(R.id.assembly_count)).check(matches(withText("9 / 9")));
            onView(withId(R.id.finish_assembly)).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText("Сборка № 01")));
            onView(withId(R.id.build_detail_rank)).check(matches(withText("B"))); capture("build-detail");
            scenario.recreate(); onView(withId(R.id.screen_title)).check(matches(withText("Сборка № 01")));
            onView(withText("AMD Ryzen 5 5600")).perform(scrollTo(),click());
            onView(withId(R.id.component_name)).check(matches(withText("AMD Ryzen 5 5600")));
            pressBack(); pressBack();
            onView(withId(R.id.assembly_count)).check(matches(withText("0 / 9")));
            onView(withId(R.id.builds_fragment)).perform(click()); capture("build-list");
            onView(withText("Сборка № 01")).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText("Сборка № 01"))); pressBack();
            onView(withId(R.id.inventory_fragment)).perform(click());
            onView(withId(R.id.inventory_list)).check((view,error) -> assertEquals(1,((RecyclerView)view).getAdapter().getItemCount()));
            onView(withText("Intel Core i5-12400F")).check(matches(isDisplayed()));
            assertEquals(balance,state(scenario).player.getBalance());
        }
        try (ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.builds_fragment)).perform(click());
            onView(withText("Сборка № 01")).perform(click());
            onView(withId(R.id.build_detail_rank)).check(matches(withText("B")));
            assertEquals(balance,state(scenario).player.getBalance());
        }
    }
    @Test public void buildsAndFreePartsAreIsolatedWhenSwitchingAccounts() {
        seed(a,false); seed(b,false); String aBuild;
        try (ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.assembly_fragment)).perform(click()); chooseAll(false);
            onView(withId(R.id.finish_assembly)).perform(click()); onView(withId(R.id.build_detail_rank)).check(matches(withText("B")));
            aBuild=state(scenario).player.getBuilds().get(0).getId();
            switchUser(b);
            onView(withId(R.id.build_detail_missing)).check(matches(isDisplayed()));
            assertTrue(state(scenario).player.getBuilds().isEmpty()); assertEquals(9,state(scenario).player.getInventory().size());
            pressBack(); onView(withId(R.id.assembly_count)).check(matches(withText("0 / 9"))); chooseAll(false);
            onView(withId(R.id.finish_assembly)).perform(click()); onView(withId(R.id.build_detail_rank)).check(matches(withText("B")));
            assertNotEquals(aBuild,state(scenario).player.getBuilds().get(0).getId());
            switchUser(a); onView(withId(R.id.build_detail_missing)).check(matches(isDisplayed())); pressBack();
            awaitPlayerShell(scenario);
            onView(withId(R.id.builds_fragment)).perform(click()); onView(withText("Сборка № 01")).perform(click());
            onView(withId(R.id.build_detail_rank)).check(matches(withText("B")));
            assertEquals(aBuild,state(scenario).player.getBuilds().get(0).getId()); assertTrue(state(scenario).player.getInventory().isEmpty());
        }
    }
    private void switchUser(String uid) { InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> app.getAuth().setUser(user(uid))); onIdle(); }
    private void awaitPlayerShell(ActivityScenario<MainActivity> scenario) {
        long deadline=android.os.SystemClock.uptimeMillis()+3000;
        final boolean[] ready={false};
        while(!ready[0] && android.os.SystemClock.uptimeMillis()<deadline) {
            scenario.onActivity(activity -> {
                androidx.navigation.fragment.NavHostFragment root=(androidx.navigation.fragment.NavHostFragment)activity.getSupportFragmentManager().findFragmentById(R.id.screen_container);
                androidx.navigation.NavBackStackEntry current=root.getNavController().getCurrentBackStackEntry();
                ready[0]=current!=null && current.getDestination().getId()==R.id.player_shell_fragment
                        && current.getLifecycle().getCurrentState()==androidx.lifecycle.Lifecycle.State.RESUMED;
            });
            if(!ready[0]) android.os.SystemClock.sleep(20);
        }
        assertTrue("Player shell is not ready after the back transition",ready[0]);
    }
    private PlayerGameState state(ActivityScenario<MainActivity> scenario) {
        onIdle(); final PlayerGameState[] result={null};
        scenario.onActivity(activity -> result[0]=new ViewModelProvider(activity,app.getContainer().getPlayerGameViewModelFactory()).get(PlayerGameViewModel.class).getState().getValue());
        return result[0];
    }
    private void capture(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync(); android.os.SystemClock.sleep(250);
        File folder=app.getExternalFilesDir("assembly-screenshots"); assertNotNull(folder);
        Bitmap bitmap=InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot(); assertNotNull(bitmap);
        try(FileOutputStream output=new FileOutputStream(new File(folder,name+".png"))) { bitmap.compress(Bitmap.CompressFormat.PNG,100,output); }
        finally { bitmap.recycle(); }
    }
}
