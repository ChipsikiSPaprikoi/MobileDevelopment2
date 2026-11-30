package com.example.pocketpcworkshop.data.catalog;

import android.content.Context;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.io.File;
import java.util.concurrent.Executors;

public final class CatalogRepositories {
    private CatalogRepositories() { }
    public static CatalogRepository remote(Context context) {
        Context app = context.getApplicationContext();
        return new RemoteCatalogRepository(RetrofitCatalogDataSource.create(),
                new FileCatalogCache(new File(app.getFilesDir(), "catalog-cache.json")),
                new CatalogAssetDataSource(app.getAssets())::readJson, Executors.newSingleThreadExecutor());
    }
}
