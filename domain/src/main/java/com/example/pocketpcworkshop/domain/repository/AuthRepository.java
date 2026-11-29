package com.example.pocketpcworkshop.domain.repository;

import com.example.pocketpcworkshop.domain.auth.AuthCallback;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.auth.SessionObserver;
import com.example.pocketpcworkshop.domain.auth.SessionSubscription;

public interface AuthRepository {
    AuthUser getCurrentUser();
    SessionSubscription observeSession(SessionObserver observer);
    void register(String login, String email, String password, AuthCallback callback);
    void signIn(String email, String password, AuthCallback callback);
    void signOut();
}
