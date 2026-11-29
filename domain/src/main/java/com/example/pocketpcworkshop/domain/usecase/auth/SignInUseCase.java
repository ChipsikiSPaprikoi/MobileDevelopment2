package com.example.pocketpcworkshop.domain.usecase.auth;

import com.example.pocketpcworkshop.domain.auth.AuthCallback;
import com.example.pocketpcworkshop.domain.auth.AuthError;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;

public final class SignInUseCase {
    private final AuthRepository repository;
    public SignInUseCase(AuthRepository repository) { this.repository = repository; }
    public void execute(String email, String password, AuthCallback callback) {
        String address = AuthInput.trimmed(email);
        if (!AuthInput.validEmail(address)) { callback.onFailure(AuthError.INVALID_EMAIL); return; }
        if (password == null || password.isEmpty()) { callback.onFailure(AuthError.EMPTY_PASSWORD); return; }
        repository.signIn(address, password, callback);
    }
}
