package com.example.pocketpcworkshop.domain.usecase;

import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.List;

public final class GetCatalogCategoriesUseCase {
    private final CatalogRepository repository;

    public GetCatalogCategoriesUseCase(CatalogRepository repository) { this.repository = repository; }

    public List<ComponentCategory> execute() { return repository.getCategories(); }
}
