package com.example.pocketpcworkshop.ui.navigation;

import androidx.activity.OnBackPressedDispatcher;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.auth.AuthFragment;
import com.example.pocketpcworkshop.ui.catalog.CategoryListFragment;
import com.example.pocketpcworkshop.ui.catalog.ComponentListFragment;
import com.example.pocketpcworkshop.ui.catalog.ComponentDetailFragment;

public final class FragmentNavigator implements Navigator {
    private final FragmentManager fragments;
    private final OnBackPressedDispatcher backDispatcher;

    public FragmentNavigator(FragmentManager fragments, OnBackPressedDispatcher backDispatcher) {
        this.fragments = fragments;
        this.backDispatcher = backDispatcher;
    }

    private void open(Fragment screen) {
        fragments.beginTransaction().setReorderingAllowed(true)
                .replace(R.id.screen_container, screen).addToBackStack(null).commit();
    }

    @Override public void openCatalog() { open(new CategoryListFragment()); }
    @Override public void openCategory(ComponentCategory category) { open(ComponentListFragment.create(category)); }
    @Override public void openComponent(String id) { open(ComponentDetailFragment.create(id)); }
    @Override public void openAuth(boolean register) { open(AuthFragment.create(register)); }
    @Override public void goBack() { backDispatcher.onBackPressed(); }
}
