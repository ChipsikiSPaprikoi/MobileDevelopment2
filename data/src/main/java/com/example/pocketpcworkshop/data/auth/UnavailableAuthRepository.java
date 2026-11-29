package com.example.pocketpcworkshop.data.auth;

import com.example.pocketpcworkshop.domain.auth.AuthCallback;
import com.example.pocketpcworkshop.domain.auth.AuthError;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.auth.SessionObserver;
import com.example.pocketpcworkshop.domain.auth.SessionSubscription;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;

/** Safe pre-configuration state; never pretends to create an account or a session. */
final class UnavailableAuthRepository implements AuthRepository {
    @Override public AuthUser getCurrentUser() { return null; }
    @Override public SessionSubscription observeSession(SessionObserver observer) {
        observer.onSessionChanged(null);
        return () -> { };
    }
    @Override public void register(String login, String email, String password, AuthCallback callback) {
        callback.onFailure(AuthError.NOT_CONFIGURED);
    }
    @Override public void signIn(String email, String password, AuthCallback callback) {
        callback.onFailure(AuthError.NOT_CONFIGURED);
    }
    @Override public void signOut() { }
}
