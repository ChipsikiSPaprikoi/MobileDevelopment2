package com.example.pocketpcworkshop.data.catalog;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.Assert.*;

public class CatalogJsonReaderTest {
    private JSONObject catalog() throws Exception {
        JSONObject attribute = new JSONObject().put("type", "SOCKET").put("value", "AM4");
        JSONObject component = new JSONObject()
                .put("id", "test-cpu").put("category", "CPU").put("name", "Test CPU")
                .put("manufacturer", "Test").put("summary", "Test summary")
                .put("rank", "C").put("marketPrice", 100)
                .put("specifications", new JSONArray().put(attribute))
                .put("compatibility", new JSONArray().put(attribute))
                .put("sources", new JSONArray().put("https://example.com/specifications"))
                .put("hardware", new JSONObject().put("metrics", new JSONObject().put("CPU_BASE_W", 65).put("CPU_PEAK_W", 88))
                        .put("features", new JSONObject().put("SOCKETS", new JSONArray().put("AM4")).put("MEMORY_TYPES", new JSONArray().put("DDR4")))
                        .put("radiatorMounts", new JSONArray()));
        return new JSONObject().put("schemaVersion", 3).put("components", new JSONArray().put(component));
    }

    private void rejects(JSONObject document) {
        assertThrows(IOException.class, () -> new CatalogJsonReader().read(new StringReader(document.toString())));
    }

    @Test public void rejectsUnsupportedSchemaAndEmptyCatalog() throws Exception {
        rejects(catalog().put("schemaVersion", 4));
        rejects(catalog().put("components", new JSONArray()));
    }

    @Test public void rejectsDuplicateComponentAndAttributeIds() throws Exception {
        JSONObject document = catalog();
        document.getJSONArray("components").put(document.getJSONArray("components").get(0));
        rejects(document);
        document = catalog();
        JSONArray attributes = document.getJSONArray("components").getJSONObject(0).getJSONArray("specifications");
        attributes.put(attributes.get(0));
        rejects(document);
    }

    @Test public void rejectsInvalidPricesAndMissingDetailsWithComponentContext() throws Exception {
        for (Object price : new Object[]{-1, 0, 10.5, "100"}) {
            JSONObject document = catalog();
            document.getJSONArray("components").getJSONObject(0).put("marketPrice", price);
            IOException error = assertThrows(IOException.class,
                    () -> new CatalogJsonReader().read(new StringReader(document.toString())));
            assertTrue(error.getMessage().contains("test-cpu"));
        }
        for (String field : new String[]{"name", "manufacturer", "summary", "rank", "category"}) {
            JSONObject document = catalog();
            document.getJSONArray("components").getJSONObject(0).put(field, " ");
            rejects(document);
        }
        JSONObject document = catalog();
        document.getJSONArray("components").getJSONObject(0).put("rank", "SSS");
        rejects(document);
        document = catalog();
        document.getJSONArray("components").getJSONObject(0).put("compatibility", new JSONArray());
        rejects(document);
    }

    @Test public void rejectsBrokenSourcesAndTrailingOrTruncatedContent() throws Exception {
        JSONObject document = catalog();
        document.getJSONArray("components").getJSONObject(0).put("sources", new JSONArray().put("not a URL"));
        rejects(document);
        String valid = catalog().toString();
        for (String broken : new String[]{valid + " {}", valid.substring(0, valid.length() - 3), "[]"}) {
            assertThrows(IOException.class, () -> new CatalogJsonReader().read(new StringReader(broken)));
        }
    }
}
