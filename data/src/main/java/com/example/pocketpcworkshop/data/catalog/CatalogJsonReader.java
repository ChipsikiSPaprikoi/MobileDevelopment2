package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.AttributeType;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentAttribute;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.model.Rank;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Maps versioned JSON data to domain objects without Android resources or UI dependencies. */
public final class CatalogJsonReader {
    public List<Component> read(Reader input) throws IOException {
        StringBuilder json = new StringBuilder();
        char[] buffer = new char[4096];
        int count;
        while ((count = input.read(buffer)) != -1) json.append(buffer, 0, count);

        try {
            JSONTokener tokens = new JSONTokener(json.toString());
            Object root = tokens.nextValue();
            if (!(root instanceof JSONObject) || tokens.nextClean() != 0) {
                throw new IllegalArgumentException("Expected a single catalog JSON object");
            }
            JSONObject catalog = (JSONObject) root;
            if (integer(catalog, "schemaVersion") != 3) {
                throw new IllegalArgumentException("Unsupported catalog schema version");
            }
            JSONArray entries = catalog.getJSONArray("components");
            if (entries.length() == 0) throw new IllegalArgumentException("Catalog is empty");
            List<Component> components = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);
                String id = text(entry, "id");
                if (!id.matches("[a-z0-9]+(?:-[a-z0-9]+)*") || !ids.add(id)) {
                    throw new IllegalArgumentException("Invalid or duplicate component ID: " + id);
                }
                try {
                    long price = integer(entry, "marketPrice");
                    if (price <= 0) throw new IllegalArgumentException("Market price must be positive");
                    validateSources(entry.getJSONArray("sources"));
                    components.add(new Component(id,
                            ComponentCategory.valueOf(text(entry, "category")),
                            text(entry, "name"), text(entry, "manufacturer"), text(entry, "summary"),
                            Rank.valueOf(text(entry, "rank")), price,
                            attributes(entry.getJSONArray("specifications")),
                            attributes(entry.getJSONArray("compatibility")),
                            new HardwareJsonReader().read(entry.getJSONObject("hardware"), ComponentCategory.valueOf(text(entry, "category")))));
                } catch (JSONException | IllegalArgumentException e) {
                    throw new IOException("Invalid catalog component " + id + ": " + e.getMessage(), e);
                }
            }
            return Collections.unmodifiableList(components);
        } catch (JSONException | IllegalArgumentException e) {
            throw new IOException("Invalid catalog JSON: " + e.getMessage(), e);
        }
    }

    private static String text(JSONObject object, String key) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
            throw new IllegalArgumentException("Expected non-empty string: " + key);
        }
        return ((String) value).trim();
    }

    private static long integer(JSONObject object, String key) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof Integer) && !(value instanceof Long)) {
            throw new IllegalArgumentException("Expected integer: " + key);
        }
        return ((Number) value).longValue();
    }

    private static List<ComponentAttribute> attributes(JSONArray array) throws JSONException {
        if (array.length() == 0) throw new IllegalArgumentException("Missing technical attributes");
        List<ComponentAttribute> attributes = new ArrayList<>();
        Set<AttributeType> types = EnumSet.noneOf(AttributeType.class);
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.getJSONObject(i);
            AttributeType type = AttributeType.valueOf(text(item, "type"));
            if (!types.add(type)) throw new IllegalArgumentException("Duplicate technical attribute: " + type);
            attributes.add(new ComponentAttribute(type, text(item, "value")));
        }
        return attributes;
    }

    private static void validateSources(JSONArray sources) throws JSONException {
        if (sources.length() == 0) throw new IllegalArgumentException("Missing specification source");
        for (int i = 0; i < sources.length(); i++) {
            Object value = sources.get(i);
            if (!(value instanceof String)) throw new IllegalArgumentException("Invalid source URL");
            try {
                URI source = new URI((String) value);
                if (!"https".equals(source.getScheme()) || source.getHost() == null) {
                    throw new IllegalArgumentException("Expected HTTPS source URL");
                }
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException("Invalid source URL", e);
            }
        }
    }
}
