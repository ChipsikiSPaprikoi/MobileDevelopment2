package com.example.pocketpcworkshop.ui.catalog;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.domain.usecase.GetCatalogCategoriesUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetCategoryComponentsUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetComponentUseCase;

public final class CatalogViewModelFactory implements ViewModelProvider.Factory {
    private final GetCatalogCategoriesUseCase getCategories;
    private final GetCategoryComponentsUseCase getComponents;
    private final GetComponentUseCase getComponent;

    public CatalogViewModelFactory(GetCatalogCategoriesUseCase getCategories,
                                   GetCategoryComponentsUseCase getComponents, GetComponentUseCase getComponent) {
        this.getCategories = getCategories;
        this.getComponents = getComponents;
        this.getComponent = getComponent;
    }

    @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass == CatalogViewModel.class) {
            return modelClass.cast(new CatalogViewModel(getCategories, getComponents, getComponent));
        }
        throw new IllegalArgumentException("Unsupported ViewModel: " + modelClass.getName());
    }
}
