package com.example.pocketpcworkshop.testing;

import com.example.pocketpcworkshop.domain.auth.*;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

/** Test fixture only; it is not a runtime dependency of app or data. */
public final class FakeAuthRepository implements AuthRepository {
    private final Set<SessionObserver> observers = new LinkedHashSet<>();
    private AuthUser current;
    private Runnable pending;
    public boolean configured = true;
    public boolean defer;
    public AuthError nextError;
    public int registerCalls, signInCalls, signOutCalls;
    public String lastLogin, lastEmail, lastPassword;

    public synchronized void reset() {
        current = null; pending = null; configured = true; defer = false; nextError = null;
        registerCalls = 0; signInCalls = 0; signOutCalls = 0;
        lastLogin = null; lastEmail = null; lastPassword = null;
        publish();
    }
    public synchronized void setUser(AuthUser user) { current = user; publish(); }
    @Override public synchronized AuthUser getCurrentUser() { return current; }
    @Override public synchronized SessionSubscription observeSession(SessionObserver observer) {
        observers.add(observer); observer.onSessionChanged(current);
        return () -> { synchronized (FakeAuthRepository.this) { observers.remove(observer); } };
    }
    public synchronized int observerCount() { return observers.size(); }
    @Override public synchronized void register(String login, String email, String password, AuthCallback callback) {
        registerCalls++; lastLogin = login; lastEmail = email; lastPassword = password;
        perform(() -> succeed(new AuthUser("user-" + email, login, email), callback), callback);
    }
    @Override public synchronized void signIn(String email, String password, AuthCallback callback) {
        signInCalls++; lastEmail = email; lastPassword = password;
        perform(() -> {
            if ("test@example.com".equals(email) && "secure123".equals(password)) {
                succeed(new AuthUser("existing-user", "Assembler", email), callback);
            } else callback.onFailure(AuthError.INVALID_CREDENTIALS);
        }, callback);
    }
    @Override public synchronized void signOut() { signOutCalls++; current = null; publish(); }
    public synchronized void completePending() {
        Runnable operation = pending; pending = null;
        if (operation != null) operation.run();
    }
    private void perform(Runnable success, AuthCallback callback) {
        Runnable operation = () -> {
            if (!configured) callback.onFailure(AuthError.NOT_CONFIGURED);
            else if (nextError != null) { AuthError error = nextError; nextError = null; callback.onFailure(error); }
            else success.run();
        };
        if (defer) pending = operation; else operation.run();
    }
    private void succeed(AuthUser user, AuthCallback callback) { current = user; publish(); callback.onSuccess(user); }
    private void publish() { for (SessionObserver observer : new ArrayList<>(observers)) observer.onSessionChanged(current); }
}
