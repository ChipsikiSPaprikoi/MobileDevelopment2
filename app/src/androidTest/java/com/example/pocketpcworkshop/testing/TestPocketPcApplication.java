package com.example.pocketpcworkshop.testing;
import com.example.pocketpcworkshop.app.AppContainer;
import com.example.pocketpcworkshop.app.PocketPcApplication;
public class TestPocketPcApplication extends PocketPcApplication {
    private final FakeAuthRepository auth = new FakeAuthRepository();
    @Override protected AppContainer createContainer() { return new AppContainer(this, auth); }
    public FakeAuthRepository getAuth() { return auth; }
}
