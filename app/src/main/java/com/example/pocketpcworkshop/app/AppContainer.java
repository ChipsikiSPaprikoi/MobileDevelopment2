package com.example.pocketpcworkshop.app;

import android.content.res.AssetManager;
import com.example.pocketpcworkshop.data.catalog.CatalogAssetDataSource;
import com.example.pocketpcworkshop.data.catalog.LocalCatalogRepository;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.io.IOException;

/** Application-level composition root; UI code does not construct data sources. */
public final class AppContainer {
    private final CatalogRepository catalogRepository;

    public AppContainer(AssetManager assets) {
        try {
            catalogRepository = new LocalCatalogRepository(new CatalogAssetDataSource(assets).load());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load the packaged component catalog", e);
        }
    }

    public CatalogRepository getCatalogRepository() { return catalogRepository; }
}
