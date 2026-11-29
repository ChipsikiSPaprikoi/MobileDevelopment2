package com.example.pocketpcworkshop.domain.usecase.auth;

import com.example.pocketpcworkshop.domain.repository.AuthRepository;
public final class SignOutUseCase {
    private final AuthRepository repository;
    public SignOutUseCase(AuthRepository repository) { this.repository = repository; }
    public void execute() { repository.signOut(); }
}
