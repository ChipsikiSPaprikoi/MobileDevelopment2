package com.example.pocketpcworkshop.ui.catalog;

import androidx.lifecycle.ViewModel;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.List;

/** Read-only preview snapshot shared by catalog screens across configuration changes. */
public final class CatalogViewModel extends ViewModel {
    private final CatalogRepository repository;

    public CatalogViewModel(CatalogRepository repository) { this.repository = repository; }
    public List<ComponentCategory> getCategories() { return repository.getCategories(); }
    public List<Component> getComponents(ComponentCategory category) { return repository.getComponents(category); }
    public Component findComponent(String id) { return repository.findComponent(id); }
}
