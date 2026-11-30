package com.example.pocketpcworkshop.ui.catalog;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentAttribute;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import com.example.pocketpcworkshop.ui.main.MainActivity;
import org.hamcrest.Matcher;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeUp;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CatalogNavigationTest {
    @Test public void allNineCategoriesAndAllOneHundredEightyCardsShowTheSelectedData() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            AtomicReference<CatalogRepository> reference = new AtomicReference<>();
            scenario.onActivity(activity -> reference.set(((PocketPcApplication) activity.getApplication())
                    .getContainer().getCatalogRepository()));
            CatalogRepository repository = reference.get();
            onView(withId(R.id.open_catalog)).perform(click());
            int opened = 0;
            for (int index = 0; index < repository.getCategories().size(); index++) {
                ComponentCategory category = repository.getCategories().get(index);
                onView(withId(R.id.catalog_rows)).perform(scrollToPosition(index));
                onView(withText(CatalogResources.categoryName(category))).perform(click());
                onView(withId(R.id.screen_title)).check(matches(withText(CatalogResources.categoryName(category))));
                List<Component> components = repository.getComponents(category);
                for (int position = 0; position < components.size(); position++) {
                    Component component = components.get(position);
                    onView(withId(R.id.catalog_rows)).perform(scrollToPosition(position));
                    onView(withText(component.getName())).perform(click());
                    onView(withId(R.id.component_name)).check(matches(withText(component.getName())));
                    onView(withId(R.id.component_rank)).check(matches(withText(component.getRank().getLabel())));
                    onView(withId(R.id.component_price)).check((view, error) -> {
                        if (error != null) throw error;
                        assertEquals(CatalogResources.price(view.getContext(), component.getMarketPrice()),
                                ((TextView) view).getText().toString());
                    });
                    checkAttributes(R.id.specifications_rows, component.getSpecifications());
                    checkAttributes(R.id.compatibility_rows, component.getCompatibility());
                    opened++;
                    pressBack();
                    onView(withId(R.id.screen_title)).check(matches(withText(CatalogResources.categoryName(category))));
                }
                pressBack();
                onView(withId(R.id.screen_title)).check(matches(withText("Каталог")));
            }
            assertEquals(180, opened);
            pressBack();
            onView(withId(R.id.open_catalog)).check(matches(isDisplayed()));
        }
    }

    @Test public void selectedComponentAndBackStackSurviveActivityRecreation() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_catalog)).perform(click());
            onView(withText("Процессоры")).perform(click());
            onView(withId(R.id.catalog_rows)).perform(scrollToPosition(componentPosition(scenario,
                    ComponentCategory.CPU, "intel-core-i3-12100f")));
            onView(withText("Intel Core i3-12100F")).perform(click());
            captureNewComponent();
            scenario.recreate();
            onView(withId(R.id.component_name)).check(matches(withText("Intel Core i3-12100F")));
            onView(withText("LGA1700")).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
            pressBack();
            onView(withId(R.id.screen_title)).check(matches(withText("Процессоры")));
            pressBack();
            onView(withId(R.id.screen_title)).check(matches(withText("Каталог")));
        }
    }

    @Test public void authSwitchingAndReturnToWelcomeStillWork() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_login)).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText("Вход")));
            onView(withId(R.id.switch_auth)).perform(scrollTo(), click());
            onView(withId(R.id.screen_title)).check(matches(withText("Регистрация")));
            scenario.recreate();
            onView(withId(R.id.screen_title)).check(matches(withText("Регистрация")));
            onView(withId(R.id.navigate_back)).perform(scrollTo(), click());
            onView(withId(R.id.open_catalog)).check(matches(isDisplayed()));
        }
    }

    @Test public void registrationEntryAndSwitchedLoginSurviveRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_registration)).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText("Регистрация")));
            scenario.recreate();
            onView(withId(R.id.screen_title)).check(matches(withText("Регистрация")));
            onView(withId(R.id.switch_auth)).perform(scrollTo(), click());
            scenario.recreate();
            onView(withId(R.id.screen_title)).check(matches(withText("Вход")));
            onView(withId(R.id.repeat_password_group)).check(matches(withEffectiveVisibility(Visibility.GONE)));
            onView(withId(R.id.navigate_back)).perform(scrollTo(), click());
            onView(withId(R.id.open_catalog)).check(matches(isDisplayed()));
        }
    }

    @Test public void listPositionAndLongCardScrollSurviveRecreationAndReturn() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_catalog)).perform(click());
            onView(withId(R.id.catalog_rows)).perform(scrollToPosition(7));
            onView(withText("Охлаждение процессора")).perform(click());
            onView(withId(R.id.catalog_rows)).perform(scrollToPosition(componentPosition(scenario,
                    ComponentCategory.COOLER, "corsair-h150i-elite-capellix-xt")));
            AtomicInteger firstPosition = new AtomicInteger();
            onView(withId(R.id.catalog_rows)).check((view, error) -> {
                if (error != null) throw error;
                firstPosition.set(((LinearLayoutManager) ((RecyclerView) view).getLayoutManager()).findFirstVisibleItemPosition());
            });
            onView(withText("Corsair iCUE H150i ELITE CAPELLIX XT")).perform(click());
            onView(isAssignableFrom(NestedScrollView.class)).perform(swipeUp());
            AtomicInteger scroll = new AtomicInteger();
            onView(isAssignableFrom(NestedScrollView.class)).check((view, error) -> {
                if (error != null) throw error;
                scroll.set(view.getScrollY());
                assertTrue("Long card should be scrolled", scroll.get() > 0);
            });
            scenario.recreate();
            onView(isAssignableFrom(NestedScrollView.class)).check((view, error) -> {
                if (error != null) throw error;
                assertEquals(scroll.get(), view.getScrollY());
            });
            pressBack();
            onView(withId(R.id.catalog_rows)).check((view, error) -> {
                if (error != null) throw error;
                assertEquals(firstPosition.get(), ((LinearLayoutManager) ((RecyclerView) view).getLayoutManager()).findFirstVisibleItemPosition());
            });
            scenario.recreate();
            onView(withId(R.id.catalog_rows)).check((view, error) -> {
                if (error != null) throw error;
                assertEquals(firstPosition.get(), ((LinearLayoutManager) ((RecyclerView) view).getLayoutManager()).findFirstVisibleItemPosition());
            });
        }
    }

    private static int componentPosition(ActivityScenario<MainActivity> scenario,
                                         ComponentCategory category, String id) {
        AtomicInteger position = new AtomicInteger(-1);
        scenario.onActivity(activity -> {
            List<Component> parts = ((PocketPcApplication) activity.getApplication())
                    .getContainer().getCatalogRepository().getComponents(category);
            for (int i = 0; i < parts.size(); i++) if (parts.get(i).getId().equals(id)) position.set(i);
        });
        assertTrue("Missing catalog component: " + id, position.get() >= 0);
        return position.get();
    }

    private static void captureNewComponent() throws Exception {
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        android.content.Context context = androidx.test.core.app.ApplicationProvider.getApplicationContext();
        java.io.File folder = context.getExternalFilesDir("catalog-screenshots");
        assertNotNull(folder);
        android.graphics.Bitmap screenshot = androidx.test.platform.app.InstrumentationRegistry
                .getInstrumentation().getUiAutomation().takeScreenshot();
        assertNotNull(screenshot);
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(new java.io.File(folder, "intel-c.png"))) {
            screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output);
        } finally { screenshot.recycle(); }
    }

    private static void checkAttributes(int containerId, List<ComponentAttribute> attributes) {
        onView(withId(containerId)).check((view, error) -> {
            if (error != null) throw error;
            LinearLayout rows = (LinearLayout) view;
            assertEquals(attributes.size(), rows.getChildCount());
            for (int i = 0; i < attributes.size(); i++) {
                View row = rows.getChildAt(i);
                TextView name = row.findViewById(R.id.attribute_name);
                TextView value = row.findViewById(R.id.attribute_value);
                assertEquals(view.getContext().getString(CatalogResources.attributeName(attributes.get(i).getType())),
                        name.getText().toString());
                assertEquals(attributes.get(i).getValue(), value.getText().toString());
            }
        });
    }

    private static ViewAction scrollToPosition(int position) {
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() {
                return allOf(isDisplayed(), isAssignableFrom(RecyclerView.class));
            }
            @Override public String getDescription() { return "Scroll catalog to item " + position; }
            @Override public void perform(UiController controller, View view) {
                ((RecyclerView) view).scrollToPosition(position);
                controller.loopMainThreadUntilIdle();
            }
        };
    }
}
