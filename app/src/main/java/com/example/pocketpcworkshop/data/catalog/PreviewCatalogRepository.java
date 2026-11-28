package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentAttribute;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.model.Rank;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static com.example.pocketpcworkshop.domain.model.AttributeType.*;
import static com.example.pocketpcworkshop.domain.model.ComponentCategory.*;

/** Preview facts from the supplied Figma export; no assumed prices or specifications. */
public final class PreviewCatalogRepository implements CatalogRepository {
    private final List<ComponentCategory> categories = Collections.unmodifiableList(
            Arrays.asList(ComponentCategory.values()));
    private final Map<ComponentCategory, List<Component>> byCategory = new EnumMap<>(ComponentCategory.class);
    private final Map<String, Component> byId = new LinkedHashMap<>();

    public PreviewCatalogRepository() {
        List<Component> entries = Arrays.asList(
            new Component("amd-ryzen-5-5600", CPU, "AMD Ryzen 5 5600", "AMD", "AM4", Rank.B, 8500L,
                Arrays.asList(new ComponentAttribute(CORES_THREADS, "6 / 12"),
                    new ComponentAttribute(FREQUENCY, "3,5–4,4 ГГц"), new ComponentAttribute(TDP, "65 Вт")),
                Arrays.asList(new ComponentAttribute(SOCKET, "AM4"), new ComponentAttribute(MEMORY_TYPE, "DDR4"))),
            new Component("amd-ryzen-5-5500", CPU, "AMD Ryzen 5 5500", "AMD", "AM4", Rank.C, 6400L,
                Collections.emptyList(), Collections.singletonList(new ComponentAttribute(SOCKET, "AM4"))),
            new Component("intel-core-i5-12400f", CPU, "Intel Core i5-12400F", "Intel", "LGA1700", Rank.B, 9600L,
                Collections.singletonList(new ComponentAttribute(CORES, "6")),
                Collections.singletonList(new ComponentAttribute(SOCKET, "LGA1700"))),
            new Component("msi-geforce-rtx-3060", GPU, "GeForce RTX 3060", "MSI", "12 ГБ GDDR6", Rank.B, null,
                Collections.singletonList(new ComponentAttribute(VIDEO_MEMORY, "12 ГБ GDDR6")), Collections.emptyList()),
            new Component("kingston-fury-beast", RAM, "Kingston Fury Beast", "Kingston", "DDR4 · 16 ГБ", Rank.B, null,
                Collections.singletonList(new ComponentAttribute(RAM_CAPACITY, "16 ГБ")),
                Collections.singletonList(new ComponentAttribute(MEMORY_TYPE, "DDR4"))),
            new Component("msi-b550m-pro-vdh", MOTHERBOARD, "MSI B550M PRO-VDH", "MSI", "AM4 · microATX", Rank.B, null,
                Collections.singletonList(new ComponentAttribute(FORM_FACTOR, "microATX")),
                Collections.singletonList(new ComponentAttribute(SOCKET, "AM4"))),
            new Component("wd-blue-sn570", STORAGE, "WD Blue SN570", "Western Digital", "1 ТБ", Rank.B, null,
                Collections.singletonList(new ComponentAttribute(STORAGE_CAPACITY, "1 ТБ")), Collections.emptyList()),
            new Component("corsair-cx650", PSU, "Corsair CX650", "Corsair", "650 Вт", Rank.B, null,
                Collections.singletonList(new ComponentAttribute(POWER, "650 Вт")), Collections.emptyList()),
            new Component("deepcool-matrexx-40", CASE, "DeepCool MATREXX 40", "DeepCool", "microATX", Rank.C, null,
                Collections.singletonList(new ComponentAttribute(FORM_FACTOR, "microATX")), Collections.emptyList()),
            new Component("deepcool-ag400", COOLER, "DeepCool AG400", "DeepCool", "AM4", Rank.B, null,
                Collections.emptyList(), Collections.singletonList(new ComponentAttribute(SOCKET, "AM4"))),
            new Component("arctic-p12-pwm", FAN, "Arctic P12 PWM", "Arctic", "120 мм", Rank.C, null,
                Collections.singletonList(new ComponentAttribute(FAN_SIZE, "120 мм")), Collections.emptyList())
        );
        for (ComponentCategory category : categories) {
            List<Component> categoryEntries = new ArrayList<>();
            for (Component component : entries) {
                if (component.getCategory() == category) categoryEntries.add(component);
            }
            byCategory.put(category, Collections.unmodifiableList(categoryEntries));
        }
        for (Component component : entries) {
            if (byId.put(component.getId(), component) != null) {
                throw new IllegalStateException("Duplicate component ID: " + component.getId());
            }
        }
    }

    @Override public List<ComponentCategory> getCategories() { return categories; }

    @Override public List<Component> getComponents(ComponentCategory category) {
        List<Component> entries = byCategory.get(category);
        return entries != null ? entries : Collections.emptyList();
    }

    @Override public Component findComponent(String id) { return byId.get(id); }
}
