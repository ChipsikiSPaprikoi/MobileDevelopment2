package com.example.pocketpcworkshop.domain.usecase.auth;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;
public final class GetCurrentUserUseCase {
    private final AuthRepository repository;
    public GetCurrentUserUseCase(AuthRepository repository) { this.repository = repository; }
    public AuthUser execute() { return repository.getCurrentUser(); }
}
