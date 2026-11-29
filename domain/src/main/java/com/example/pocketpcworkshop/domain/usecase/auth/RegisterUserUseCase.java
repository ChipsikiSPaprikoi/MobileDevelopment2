package com.example.pocketpcworkshop.domain.usecase.auth;

import com.example.pocketpcworkshop.domain.auth.AuthCallback;
import com.example.pocketpcworkshop.domain.auth.AuthError;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;

public final class RegisterUserUseCase {
    private final AuthRepository repository;
    public RegisterUserUseCase(AuthRepository repository) { this.repository = repository; }
    public void execute(String login, String email, String password, String repeatedPassword, AuthCallback callback) {
        String name = AuthInput.trimmed(login);
        String address = AuthInput.trimmed(email);
        if (!AuthInput.validLogin(name)) { callback.onFailure(AuthError.INVALID_LOGIN); return; }
        if (!AuthInput.validEmail(address)) { callback.onFailure(AuthError.INVALID_EMAIL); return; }
        if (password == null || password.length() < 6) { callback.onFailure(AuthError.WEAK_PASSWORD); return; }
        if (!password.equals(repeatedPassword)) { callback.onFailure(AuthError.PASSWORDS_DIFFER); return; }
        repository.register(name, address, password, callback);
    }
}
