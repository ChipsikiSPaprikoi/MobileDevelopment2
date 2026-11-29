package com.example.pocketpcworkshop.ui.navigation;

import com.example.pocketpcworkshop.domain.model.ComponentCategory;

public interface Navigator {
    void openCatalog();
    void openCategory(ComponentCategory category);
    void openComponent(String componentId);
    void openAuth(boolean register);
    void openPlayer();
    void openProfile();
    void requireSignIn();
    void goBack();
}
