package com.example.pocketpcworkshop.ui.catalog;

import android.view.View;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.ui.main.MainActivity;
import org.hamcrest.Matcher;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.allOf;

@RunWith(AndroidJUnit4.class)
public class CatalogNavigationTest {
    private static final String[] CATEGORIES = {
            "Процессоры", "Видеокарты", "Оперативная память", "Материнские платы",
            "Накопители SSD/HDD", "Блоки питания", "Корпуса", "Охлаждение процессора", "Корпусные вентиляторы"
    };
    private static final String[][] COMPONENTS = {
            {"AMD Ryzen 5 5600", "AMD Ryzen 5 5500", "Intel Core i5-12400F"},
            {"GeForce RTX 3060"}, {"Kingston Fury Beast"}, {"MSI B550M PRO-VDH"}, {"WD Blue SN570"},
            {"Corsair CX650"}, {"DeepCool MATREXX 40"}, {"DeepCool AG400"}, {"Arctic P12 PWM"}
    };

    @Test public void allNineCategoriesAndAllElevenCardsOpenTheSelectedComponent() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_catalog)).perform(click());
            for (int category = 0; category < CATEGORIES.length; category++) {
                onView(withId(R.id.catalog_rows)).perform(scrollToPosition(category));
                onView(withText(CATEGORIES[category])).perform(click());
                onView(withId(R.id.screen_title)).check(matches(withText(CATEGORIES[category])));
                for (int component = 0; component < COMPONENTS[category].length; component++) {
                    onView(withId(R.id.catalog_rows)).perform(scrollToPosition(component));
                    onView(withText(COMPONENTS[category][component])).perform(click());
                    onView(withId(R.id.component_name)).check(matches(withText(COMPONENTS[category][component])));
                    onView(withId(R.id.screen_title)).check(matches(withText("Комплектующее")));
                    if (category != 0) onView(withId(R.id.component_price)).check(matches(withText("—")));
                    pressBack();
                    onView(withId(R.id.screen_title)).check(matches(withText(CATEGORIES[category])));
                }
                pressBack();
                onView(withId(R.id.screen_title)).check(matches(withText("Каталог")));
            }
            pressBack();
            onView(withId(R.id.open_catalog)).check(matches(isDisplayed()));
        }
    }

    @Test public void selectedComponentAndBackStackSurviveActivityRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_catalog)).perform(click());
            onView(withText("Процессоры")).perform(click());
            onView(withText("Intel Core i5-12400F")).perform(click());
            scenario.recreate();
            onView(withId(R.id.component_name)).check(matches(withText("Intel Core i5-12400F")));
            onView(withText("LGA1700")).check(matches(isDisplayed()));
            pressBack();
            onView(withId(R.id.screen_title)).check(matches(withText("Процессоры")));
            pressBack();
            onView(withId(R.id.screen_title)).check(matches(withText("Каталог")));
        }
    }

    @Test public void authSwitchingAndReturnToWelcomeStillWorkAfterReorganization() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_login)).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText("Вход")));
            onView(withId(R.id.switch_auth)).perform(click());
            onView(withId(R.id.screen_title)).check(matches(withText("Регистрация")));
            scenario.recreate();
            onView(withId(R.id.screen_title)).check(matches(withText("Регистрация")));
            onView(withId(R.id.navigate_back)).perform(click());
            onView(withId(R.id.open_catalog)).check(matches(isDisplayed()));
        }
    }

    private static ViewAction scrollToPosition(int position) {
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() {
                return allOf(isDisplayed(), isAssignableFrom(RecyclerView.class));
            }
            @Override public String getDescription() { return "Scroll catalog to item " + position; }
            @Override public void perform(UiController uiController, View view) {
                ((RecyclerView) view).scrollToPosition(position);
                uiController.loopMainThreadUntilIdle();
            }
        };
    }
}
