package com.example.pocketpcworkshop.domain.usecase;

import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.List;

public final class GetCategoryComponentsUseCase {
    private final CatalogRepository repository;

    public GetCategoryComponentsUseCase(CatalogRepository repository) { this.repository = repository; }

    public List<Component> execute(ComponentCategory category) { return repository.getComponents(category); }
}
