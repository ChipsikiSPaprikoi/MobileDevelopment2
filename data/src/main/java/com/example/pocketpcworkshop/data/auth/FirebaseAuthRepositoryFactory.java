package com.example.pocketpcworkshop.data.auth;

import android.content.Context;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;

public final class FirebaseAuthRepositoryFactory {
    private FirebaseAuthRepositoryFactory() { }
    public static AuthRepository create(Context context) {
        FirebaseApp app;
        try {
            app = FirebaseApp.getInstance();
        } catch (IllegalStateException notInitialized) {
            app = FirebaseApp.initializeApp(context.getApplicationContext());
        }
        return app == null ? new UnavailableAuthRepository() : new FirebaseAuthRepository(FirebaseAuth.getInstance(app));
    }
}
