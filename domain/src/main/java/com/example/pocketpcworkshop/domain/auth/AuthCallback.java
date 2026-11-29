package com.example.pocketpcworkshop.domain.auth;

public interface AuthCallback {
    void onSuccess(AuthUser user);
    void onFailure(AuthError error);
}
