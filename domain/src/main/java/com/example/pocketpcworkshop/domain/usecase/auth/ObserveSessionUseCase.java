package com.example.pocketpcworkshop.domain.usecase.auth;

import com.example.pocketpcworkshop.domain.auth.SessionObserver;
import com.example.pocketpcworkshop.domain.auth.SessionSubscription;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;
public final class ObserveSessionUseCase {
    private final AuthRepository repository;
    public ObserveSessionUseCase(AuthRepository repository) { this.repository = repository; }
    public SessionSubscription execute(SessionObserver observer) { return repository.observeSession(observer); }
}
