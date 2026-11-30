package com.example.pocketpcworkshop.ui.catalog;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogLoadCallback;
import com.example.pocketpcworkshop.domain.usecase.GetCatalogCategoriesUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetCategoryComponentsUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetComponentUseCase;
import com.example.pocketpcworkshop.domain.usecase.LoadCatalogUseCase;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

/** Fragment-scoped state; network completions are delivered on the UI executor. */
public final class CatalogViewModel extends ViewModel {
    private final GetCatalogCategoriesUseCase getCategories;
    private final GetCategoryComponentsUseCase getComponents;
    private final GetComponentUseCase getComponent;
    private final LoadCatalogUseCase loadCatalog;
    private final Executor ui;
    private final MutableLiveData<List<ComponentCategory>> categories = new MutableLiveData<>();
    private final MutableLiveData<List<Component>> components = new MutableLiveData<>();
    private final MutableLiveData<Component> component = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> error = new MutableLiveData<>(false);
    private ComponentCategory loadedCategory;
    private String loadedComponentId;
    private boolean componentLoaded, closed;
    private long generation;
    private Runnable pending;

    public CatalogViewModel(GetCatalogCategoriesUseCase getCategories,
                            GetCategoryComponentsUseCase getComponents, GetComponentUseCase getComponent,
                            LoadCatalogUseCase loadCatalog, Executor ui) {
        this.getCategories = getCategories; this.getComponents = getComponents;
        this.getComponent = getComponent; this.loadCatalog = loadCatalog; this.ui = ui;
    }
    public LiveData<List<ComponentCategory>> getCategories() { return categories; }
    public LiveData<List<Component>> getComponents() { return components; }
    public LiveData<Component> getComponent() { return component; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<Boolean> getError() { return error; }

    public void loadCategories() {
        if (categories.getValue() == null) request(() -> categories.setValue(getCategories.execute()));
    }
    public void loadComponents(ComponentCategory category) {
        if (loadedCategory != category) request(() -> {
            List<Component> result = getComponents.execute(category);
            loadedCategory = category;
            components.setValue(result);
        });
    }
    public void loadComponent(String componentId) {
        if (!componentLoaded || !Objects.equals(loadedComponentId, componentId)) request(() -> {
            Component result = getComponent.execute(componentId);
            loadedComponentId = componentId; componentLoaded = true;
            component.setValue(result);
        });
    }
    public void retry() { if (pending != null && !Boolean.TRUE.equals(loading.getValue())) request(pending); }
    private void request(Runnable read) {
        if (closed) return;
        pending = read;
        long token = ++generation;
        error.setValue(false);
        // Build restored rows synchronously when the session snapshot already exists.
        if (loadCatalog.isLoaded()) { read.run(); loading.setValue(false); return; }
        loading.setValue(true);
        loadCatalog.execute(new CatalogLoadCallback() {
            @Override public void onLoaded() { ui.execute(() -> {
                if (closed || token != generation) return;
                read.run(); loading.setValue(false);
            }); }
            @Override public void onFailure() { ui.execute(() -> {
                if (closed || token != generation) return;
                error.setValue(true); loading.setValue(false);
            }); }
        });
    }
    @Override protected void onCleared() { closed = true; generation++; pending = null; }
}
