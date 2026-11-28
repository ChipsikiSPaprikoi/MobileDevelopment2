package com.example.pocketpcworkshop.ui.catalog;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;

public final class CatalogViewModelFactory implements ViewModelProvider.Factory {
    private final CatalogRepository repository;
    public CatalogViewModelFactory(CatalogRepository repository) { this.repository = repository; }

    @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass == CatalogViewModel.class) return modelClass.cast(new CatalogViewModel(repository));
        throw new IllegalArgumentException("Unsupported ViewModel: " + modelClass.getName());
    }
}
