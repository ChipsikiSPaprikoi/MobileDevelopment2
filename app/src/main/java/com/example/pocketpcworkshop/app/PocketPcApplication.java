package com.example.pocketpcworkshop.app;

import android.app.Application;

public class PocketPcApplication extends Application {
    private AppContainer container;

    @Override public void onCreate() {
        super.onCreate();
        container = createContainer();
    }

    protected AppContainer createContainer() { return new AppContainer(this); }

    public AppContainer getContainer() { return container; }
}
