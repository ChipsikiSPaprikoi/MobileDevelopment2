package com.example.pocketpcworkshop.data.catalog;

import java.io.IOException;

public interface CatalogCache extends CatalogJsonSource {
    void write(String json) throws IOException;
}
