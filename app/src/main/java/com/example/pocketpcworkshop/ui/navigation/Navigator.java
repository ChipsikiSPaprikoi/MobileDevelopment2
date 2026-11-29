package com.example.pocketpcworkshop.ui.navigation;

import com.example.pocketpcworkshop.domain.model.ComponentCategory;

public interface Navigator {
    void openCatalog();
    void openCategory(ComponentCategory category);
    void openComponent(String componentId);
    void openAuth(boolean register);
    void openPlayer();
    void openProfile();
    void openComponentPicker(ComponentCategory category);
    void openBuild(String id);
    void openOrder(String id);
    void openBuildPicker(String orderId);
    void openOrderAssembly(String orderId);
    void returnToOrder(String orderId);
    void openSaleResult(String orderId);
    void requireSignIn();
    void goBack();
}
