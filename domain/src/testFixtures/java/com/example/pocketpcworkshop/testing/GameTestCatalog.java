package com.example.pocketpcworkshop.testing;

import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.*;
public final class GameTestCatalog implements CatalogRepository {
    public final Component cheap = component("cheap", 1000L);
    public final Component expensive = component("expensive", 200000L);
    private Component component(String id, long price) {
        return new Component(id, ComponentCategory.CPU, id, "AMD", "Test", Rank.C, price, Collections.emptyList(), Collections.emptyList());
    }
    @Override public List<ComponentCategory> getCategories() { return Collections.singletonList(ComponentCategory.CPU); }
    @Override public List<Component> getComponents(ComponentCategory category) { return Arrays.asList(cheap, expensive); }
    @Override public Component findComponent(String id) { return "cheap".equals(id) ? cheap : "expensive".equals(id) ? expensive : null; }
}
