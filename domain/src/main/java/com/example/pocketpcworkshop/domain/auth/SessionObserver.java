package com.example.pocketpcworkshop.domain.auth;

public interface SessionObserver {
    /** Null means that no account is signed in. */
    void onSessionChanged(AuthUser user);
}
