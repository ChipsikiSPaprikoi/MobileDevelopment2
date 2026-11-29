package com.example.pocketpcworkshop.app;

import android.content.res.AssetManager;
import com.example.pocketpcworkshop.data.catalog.CatalogAssetDataSource;
import com.example.pocketpcworkshop.data.catalog.LocalCatalogRepository;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import com.example.pocketpcworkshop.domain.usecase.GetCatalogCategoriesUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetCategoryComponentsUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetComponentUseCase;
import java.io.IOException;

/** Application-level composition root; UI code does not construct data sources. */
public final class AppContainer {
    private final CatalogRepository catalogRepository;
    private final GetCatalogCategoriesUseCase getCatalogCategories;
    private final GetCategoryComponentsUseCase getCategoryComponents;
    private final GetComponentUseCase getComponent;

    public AppContainer(AssetManager assets) {
        try {
            catalogRepository = new LocalCatalogRepository(new CatalogAssetDataSource(assets).load());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load the packaged component catalog", e);
        }
        getCatalogCategories = new GetCatalogCategoriesUseCase(catalogRepository);
        getCategoryComponents = new GetCategoryComponentsUseCase(catalogRepository);
        getComponent = new GetComponentUseCase(catalogRepository);
    }

    public CatalogRepository getCatalogRepository() { return catalogRepository; }
    public GetCatalogCategoriesUseCase getCatalogCategoriesUseCase() { return getCatalogCategories; }
    public GetCategoryComponentsUseCase getCategoryComponentsUseCase() { return getCategoryComponents; }
    public GetComponentUseCase getComponentUseCase() { return getComponent; }
}
