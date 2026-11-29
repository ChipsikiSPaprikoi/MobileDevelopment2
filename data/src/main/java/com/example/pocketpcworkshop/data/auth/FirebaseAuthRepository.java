package com.example.pocketpcworkshop.data.auth;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.example.pocketpcworkshop.domain.auth.AuthCallback;
import com.example.pocketpcworkshop.domain.auth.AuthError;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.auth.SessionObserver;
import com.example.pocketpcworkshop.domain.auth.SessionSubscription;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

/** Firebase SDK remains in data. Registration publishes a session only after the login is saved. */
final class FirebaseAuthRepository implements AuthRepository {
    private final FirebaseAuth auth;
    private final Set<SessionObserver> observers = new LinkedHashSet<>();
    private boolean registering;

    FirebaseAuthRepository(FirebaseAuth auth) {
        this.auth = auth;
        auth.addAuthStateListener(ignored -> publishSession());
    }

    @Override public AuthUser getCurrentUser() { return registering ? null : map(auth.getCurrentUser()); }

    @Override public SessionSubscription observeSession(SessionObserver observer) {
        observers.add(observer);
        observer.onSessionChanged(getCurrentUser());
        return () -> observers.remove(observer);
    }

    @Override public void register(String login, String email, String password, AuthCallback callback) {
        registering = true;
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(created -> {
            if (!created.isSuccessful()) {
                registering = false;
                callback.onFailure(mapError(created.getException()));
                return;
            }
            FirebaseUser user = created.getResult().getUser();
            if (user == null) {
                registering = false;
                auth.signOut();
                publishSession();
                callback.onFailure(AuthError.UNKNOWN);
                return;
            }
            UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder().setDisplayName(login).build();
            user.updateProfile(profile).addOnCompleteListener(updated -> {
                if (updated.isSuccessful()) {
                    registering = false;
                    publishSession();
                    callback.onSuccess(map(user));
                } else {
                    // Do not present an account without its requested display login as a successful registration.
                    user.delete().addOnCompleteListener(rollback -> {
                        registering = false;
                        auth.signOut();
                        publishSession();
                        callback.onFailure(AuthError.PROFILE_UPDATE_FAILED);
                    });
                }
            });
        });
    }

    @Override public void signIn(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful() && auth.getCurrentUser() != null) {
                publishSession();
                callback.onSuccess(map(auth.getCurrentUser()));
            } else callback.onFailure(mapError(task.getException()));
        });
    }

    @Override public void signOut() {
        auth.signOut();
        publishSession();
    }

    private void publishSession() {
        if (registering) return;
        AuthUser user = getCurrentUser();
        for (SessionObserver observer : new ArrayList<>(observers)) observer.onSessionChanged(user);
    }

    private static AuthUser map(FirebaseUser user) {
        if (user == null) return null;
        String email = user.getEmail() == null ? "" : user.getEmail();
        String login = user.getDisplayName();
        if (login == null || login.trim().isEmpty()) {
            int separator = email.indexOf('@');
            login = separator > 0 ? email.substring(0, separator) : "";
        }
        return new AuthUser(user.getUid(), login, email);
    }

    static AuthError mapError(Exception error) {
        if (error instanceof FirebaseNetworkException) return AuthError.NETWORK;
        if (error instanceof FirebaseTooManyRequestsException) return AuthError.TOO_MANY_REQUESTS;
        if (error instanceof FirebaseAuthWeakPasswordException) return AuthError.WEAK_PASSWORD;
        if (error instanceof FirebaseAuthUserCollisionException) return AuthError.EMAIL_IN_USE;
        if (error instanceof FirebaseAuthInvalidUserException) {
            return "ERROR_USER_DISABLED".equals(((FirebaseAuthException) error).getErrorCode())
                    ? AuthError.ACCOUNT_DISABLED : AuthError.INVALID_CREDENTIALS;
        }
        if (error instanceof FirebaseAuthInvalidCredentialsException) {
            return "ERROR_INVALID_EMAIL".equals(((FirebaseAuthException) error).getErrorCode())
                    ? AuthError.INVALID_EMAIL : AuthError.INVALID_CREDENTIALS;
        }
        if (error instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) error).getErrorCode();
            if ("ERROR_INVALID_LOGIN_CREDENTIALS".equals(code)) return AuthError.INVALID_CREDENTIALS;
            if ("ERROR_OPERATION_NOT_ALLOWED".equals(code) || "ERROR_INVALID_API_KEY".equals(code)) return AuthError.NOT_CONFIGURED;
        }
        return AuthError.UNKNOWN;
    }
}
