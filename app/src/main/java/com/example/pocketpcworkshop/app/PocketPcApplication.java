package com.example.pocketpcworkshop.app;

import android.app.Application;

public class PocketPcApplication extends Application {
    private AppContainer container;

    @Override public void onCreate() {
        super.onCreate();
        container = new AppContainer();
    }

    public AppContainer getContainer() { return container; }
}
