package com.example.pocketpcworkshop.domain.usecase;

import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;

public final class GetComponentUseCase {
    private final CatalogRepository repository;

    public GetComponentUseCase(CatalogRepository repository) { this.repository = repository; }

    /** Returns null when no catalog entry has the requested ID. */
    public Component execute(String componentId) { return repository.findComponent(componentId); }
}
