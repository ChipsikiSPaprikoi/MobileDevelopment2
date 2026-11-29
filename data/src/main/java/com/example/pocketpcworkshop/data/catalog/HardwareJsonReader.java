package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.hardware.*;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import org.json.*;
import java.util.Iterator;
/** Explicit numeric profile validation. Unknown/missing data must never imply compatibility. */
final class HardwareJsonReader {
    private double number(JSONObject object, String key) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof Number)) throw new IllegalArgumentException("Expected numeric mount parameter: " + key);
        return ((Number) value).doubleValue();
    }
    HardwareProfile read(JSONObject object, ComponentCategory category) throws JSONException {
        HardwareProfile.Builder profile = new HardwareProfile.Builder();
        JSONObject metrics = object.getJSONObject("metrics"), features = object.getJSONObject("features");
        for (Iterator<String> keys = metrics.keys(); keys.hasNext();) {
            String key = keys.next(); Object value = metrics.get(key);
            if (!(value instanceof Number)) throw new IllegalArgumentException("Expected numeric metric: " + key);
            profile.number(Metric.valueOf(key), ((Number) value).doubleValue());
        }
        for (Iterator<String> keys = features.keys(); keys.hasNext();) {
            String key = keys.next(); JSONArray values = features.getJSONArray(key);
            String[] normalized = new String[values.length()];
            for (int i = 0; i < values.length(); i++) {
                Object value = values.get(i);
                if (!(value instanceof String)) throw new IllegalArgumentException("Expected hardware feature string");
                normalized[i] = (String) value;
            }
            profile.feature(Feature.valueOf(key), normalized);
        }
        JSONArray mounts = object.getJSONArray("radiatorMounts");
        for (int i = 0; i < mounts.length(); i++) {
            JSONObject mount = mounts.getJSONObject(i);
            profile.mount(new RadiatorMount(mount.getString("position"), number(mount,"maxLength"), number(mount,"maxStack"),
                    number(mount,"gpuClearance"), number(mount,"ramClearance")));
        }
        HardwareProfile result = profile.build();
        if (!HardwareRequirements.complete(category, result)) throw new IllegalArgumentException("Incomplete hardware profile for " + category);
        return result;
    }
}
