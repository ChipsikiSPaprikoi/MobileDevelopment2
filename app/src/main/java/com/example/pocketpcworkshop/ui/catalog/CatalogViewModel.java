package com.example.pocketpcworkshop.ui.catalog;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.usecase.GetCatalogCategoriesUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetCategoryComponentsUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetComponentUseCase;
import java.util.List;
import java.util.Objects;

/** Fragment-scoped state. Only read-only LiveData is exposed to the views. */
public final class CatalogViewModel extends ViewModel {
    private final GetCatalogCategoriesUseCase getCategories;
    private final GetCategoryComponentsUseCase getComponents;
    private final GetComponentUseCase getComponent;
    private final MutableLiveData<List<ComponentCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<List<Component>> components = new MutableLiveData<>();
    private final MutableLiveData<Component> component = new MutableLiveData<>();
    private ComponentCategory loadedCategory;
    private String loadedComponentId;
    private boolean componentLoaded;

    public CatalogViewModel(GetCatalogCategoriesUseCase getCategories,
                            GetCategoryComponentsUseCase getComponents, GetComponentUseCase getComponent) {
        this.getCategories = getCategories;
        this.getComponents = getComponents;
        this.getComponent = getComponent;
    }

    public LiveData<List<ComponentCategory>> getCategories() { return categories; }
    public LiveData<List<Component>> getComponents() { return components; }
    public LiveData<Component> getComponent() { return component; }

    // The current repository is an already-loaded local snapshot; these calls do not perform I/O.
    public void loadCategories() {
        if (categories.getValue() == null) categories.setValue(getCategories.execute());
    }

    public void loadComponents(ComponentCategory category) {
        if (loadedCategory != category) {
            List<Component> result = getComponents.execute(category);
            loadedCategory = category;
            components.setValue(result);
        }
    }

    public void loadComponent(String componentId) {
        if (!componentLoaded || !Objects.equals(loadedComponentId, componentId)) {
            Component result = getComponent.execute(componentId);
            loadedComponentId = componentId;
            componentLoaded = true;
            component.setValue(result);
        }
    }
}
