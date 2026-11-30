package com.example.pocketpcworkshop.data.catalog;

import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** AtomicFile preserves the previous validated catalog if a write is interrupted. */
public final class FileCatalogCache implements CatalogCache {
    private final AtomicFile file;
    public FileCatalogCache(File path) { file = new AtomicFile(path); }
    @Override public String read() throws IOException {
        try (Reader reader = new InputStreamReader(file.openRead(), StandardCharsets.UTF_8)) {
            return CatalogJsonText.read(reader);
        }
    }
    @Override public void write(String json) throws IOException {
        FileOutputStream output = null;
        try {
            output = file.startWrite();
            output.write(json.getBytes(StandardCharsets.UTF_8));
            file.finishWrite(output);
        } catch (IOException error) {
            if (output != null) file.failWrite(output);
            throw error;
        }
    }
}
