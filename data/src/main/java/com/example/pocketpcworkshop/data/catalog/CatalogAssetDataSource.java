package com.example.pocketpcworkshop.data.catalog;

import android.content.res.AssetManager;
import com.example.pocketpcworkshop.domain.model.Component;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Only the asset-opening boundary depends on Android. */
public final class CatalogAssetDataSource {
    public static final String ASSET_PATH = "catalog/components.json";
    private final AssetManager assets;

    public CatalogAssetDataSource(AssetManager assets) { this.assets = assets; }

    public String readJson() throws IOException {
        try (Reader reader = new InputStreamReader(assets.open(ASSET_PATH), StandardCharsets.UTF_8)) {
            return CatalogJsonText.read(reader);
        }
    }

    public List<Component> load() throws IOException {
        try (Reader reader = new InputStreamReader(assets.open(ASSET_PATH), StandardCharsets.UTF_8)) {
            return new CatalogJsonReader().read(reader);
        }
    }
}
