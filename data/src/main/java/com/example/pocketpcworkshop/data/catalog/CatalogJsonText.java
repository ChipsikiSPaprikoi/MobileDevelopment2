package com.example.pocketpcworkshop.data.catalog;

import java.io.IOException;
import java.io.Reader;

final class CatalogJsonText {
    private static final int MAX_CHARACTERS = 2 * 1024 * 1024;
    private CatalogJsonText() { }
    static String read(Reader reader) throws IOException {
        StringBuilder text = new StringBuilder();
        char[] buffer = new char[4096];
        int count;
        while ((count = reader.read(buffer)) != -1) {
            if (text.length() + count > MAX_CHARACTERS) throw new IOException("Catalog is too large");
            text.append(buffer, 0, count);
        }
        return text.toString();
    }
}
