package com.example.pocketpcworkshop.ui.navigation;

import android.os.Bundle;
import androidx.activity.OnBackPressedDispatcher;
import androidx.navigation.NavController;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;

/** Keeps navigation-library details out of the screen classes. */
public final class NavigationComponentNavigator implements Navigator {
    private final NavController controller;
    private final OnBackPressedDispatcher backDispatcher;

    public NavigationComponentNavigator(NavController controller, OnBackPressedDispatcher backDispatcher) {
        this.controller = controller;
        this.backDispatcher = backDispatcher;
    }

    @Override public void openCatalog() {
        controller.navigate(R.id.action_global_catalog);
    }

    @Override public void openCategory(ComponentCategory category) {
        Bundle arguments = new Bundle();
        arguments.putString(NavigationArguments.CATEGORY, category.name());
        controller.navigate(R.id.action_categories_to_components, arguments);
    }

    @Override public void openComponent(String id) {
        Bundle arguments = new Bundle();
        arguments.putString(NavigationArguments.COMPONENT_ID, id);
        controller.navigate(R.id.action_global_component, arguments);
    }

    @Override public void openAuth(boolean register) {
        Bundle arguments = new Bundle();
        arguments.putBoolean(NavigationArguments.REGISTER, register);
        controller.navigate(R.id.action_welcome_to_auth, arguments);
    }

    @Override public void openPlayer() { controller.navigate(R.id.action_global_player); }

    @Override public void openProfile() {
        if (controller.getCurrentDestination() != null && controller.getCurrentDestination().getId() != R.id.profile_fragment) {
            controller.navigate(R.id.action_global_profile);
        }
    }

    @Override public void openComponentPicker(ComponentCategory category) {
        Bundle arguments = new Bundle(); arguments.putString(NavigationArguments.CATEGORY, category.name());
        controller.navigate(R.id.action_global_component_picker, arguments);
    }
    @Override public void openBuild(String id) {
        Bundle arguments = new Bundle(); arguments.putString("build_id", id);
        controller.navigate(R.id.action_global_build_detail, arguments);
    }

    private Bundle orderArgs(String id) { Bundle args=new Bundle();args.putString("order_id",id);return args; }
    @Override public void openOrder(String id) { controller.navigate(R.id.action_global_order_detail,orderArgs(id)); }
    @Override public void openBuildPicker(String id) { controller.navigate(R.id.action_global_build_picker,orderArgs(id)); }
    @Override public void openOrderAssembly(String id) { controller.navigate(R.id.action_global_order_assembly,orderArgs(id)); }
    @Override public void returnToOrder(String id) {
        try {
            Bundle args=controller.getBackStackEntry(R.id.order_detail_fragment).getArguments();
            if (args!=null && id.equals(args.getString("order_id")) && controller.popBackStack(R.id.order_detail_fragment,false)) return;
        } catch(IllegalArgumentException absent) { /* Restore a detail screen after a missing back stack. */ }
        openOrder(id);
    }
    @Override public void openSaleResult(String id) {
        controller.navigate(R.id.action_global_sale_result,orderArgs(id),new androidx.navigation.NavOptions.Builder()
                .setPopUpTo(R.id.order_detail_fragment,true).build());
    }
    @Override public void requireSignIn() { controller.navigate(R.id.action_global_sign_in); }

    @Override public void goBack() { backDispatcher.onBackPressed(); }
}
