package com.example.pocketpcworkshop.domain.usecase;

import com.example.pocketpcworkshop.domain.repository.CatalogLoadCallback;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;

public final class LoadCatalogUseCase {
    private final CatalogRepository repository;
    public LoadCatalogUseCase(CatalogRepository repository) { this.repository = repository; }
    public boolean isLoaded() { return repository.isLoaded(); }
    public void execute(CatalogLoadCallback callback) { repository.load(callback); }
}
