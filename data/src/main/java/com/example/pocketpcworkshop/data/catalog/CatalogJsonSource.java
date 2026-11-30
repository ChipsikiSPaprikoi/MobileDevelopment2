package com.example.pocketpcworkshop.data.catalog;

import java.io.IOException;

public interface CatalogJsonSource {
    String read() throws IOException;
}
