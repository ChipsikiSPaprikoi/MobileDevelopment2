package com.example.pocketpcworkshop.app;

import com.example.pocketpcworkshop.data.catalog.PreviewCatalogRepository;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;

/** Application-level composition root; UI code does not construct data sources. */
public final class AppContainer {
    private final CatalogRepository catalogRepository = new PreviewCatalogRepository();
    public CatalogRepository getCatalogRepository() { return catalogRepository; }
}
