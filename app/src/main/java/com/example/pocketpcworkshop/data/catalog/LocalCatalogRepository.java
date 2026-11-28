package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Indexed, immutable catalog snapshot ordered from rank C to S+. */
public final class LocalCatalogRepository implements CatalogRepository {
    private final List<ComponentCategory> categories = Collections.unmodifiableList(
            Arrays.asList(ComponentCategory.values()));
    private final Map<ComponentCategory, List<Component>> byCategory = new EnumMap<>(ComponentCategory.class);
    private final Map<String, Component> byId = new LinkedHashMap<>();

    public LocalCatalogRepository(List<Component> entries) {
        for (Component component : entries) {
            if (byId.put(component.getId(), component) != null) {
                throw new IllegalArgumentException("Duplicate component ID: " + component.getId());
            }
        }
        Comparator<Component> order = Comparator.comparingInt((Component item) -> item.getRank().ordinal())
                .thenComparing(Component::getMarketPrice, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Component::getName);
        for (ComponentCategory category : categories) {
            List<Component> categoryEntries = new ArrayList<>();
            for (Component component : byId.values()) {
                if (component.getCategory() == category) categoryEntries.add(component);
            }
            categoryEntries.sort(order);
            byCategory.put(category, Collections.unmodifiableList(categoryEntries));
        }
    }

    @Override public List<ComponentCategory> getCategories() { return categories; }

    @Override public List<Component> getComponents(ComponentCategory category) {
        List<Component> entries = byCategory.get(category);
        return entries != null ? entries : Collections.emptyList();
    }

    @Override public Component findComponent(String id) { return byId.get(id); }
}
