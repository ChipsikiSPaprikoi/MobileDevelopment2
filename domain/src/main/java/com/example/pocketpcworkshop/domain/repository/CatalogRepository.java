package com.example.pocketpcworkshop.domain.repository;

import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import java.util.List;

/** Read-only catalog contract. Implementations must return immutable snapshots. */
public interface CatalogRepository {
    /** In-memory catalogs are immediately ready; remote catalogs prepare an immutable session snapshot. */
    default boolean isLoaded() { return true; }
    default void load(CatalogLoadCallback callback) { callback.onLoaded(); }
    List<ComponentCategory> getCategories();
    List<Component> getComponents(ComponentCategory category);
    /** Returns null when the ID does not exist. */
    Component findComponent(String id);
}
