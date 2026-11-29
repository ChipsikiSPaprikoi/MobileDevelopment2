package com.example.pocketpcworkshop.domain.orders;

import com.example.pocketpcworkshop.domain.model.*;
import java.util.*;
public final class OrderRequirements {
    public enum StorageKind { SSD, HDD }
    private final Rank minimumRank;
    private final Long budget;
    private final Integer minimumRamGb, minimumStorageGb;
    private final StorageKind storageKind;
    private final Map<ComponentCategory, Component> components;
    public OrderRequirements(Rank minimumRank, Long budget, Integer minimumRamGb, Integer minimumStorageGb,
                             StorageKind storageKind, Map<ComponentCategory, Component> components) {
        this.minimumRank = Objects.requireNonNull(minimumRank);
        if ((budget != null && budget <= 0) || (minimumRamGb != null && minimumRamGb <= 0)
                || (minimumStorageGb != null && minimumStorageGb <= 0)) throw new IllegalArgumentException("Invalid requirements");
        this.budget = budget; this.minimumRamGb = minimumRamGb; this.minimumStorageGb = minimumStorageGb; this.storageKind = storageKind;
        EnumMap<ComponentCategory, Component> copy = new EnumMap<>(ComponentCategory.class);
        components.forEach((slot, part) -> { if (part.getCategory() != slot) throw new IllegalArgumentException("Wrong component slot"); copy.put(slot,part); });
        this.components = Collections.unmodifiableMap(copy);
    }
    /** Each optional constraint adds a bonus; the mandatory rank does not. */
    public int getModifierCount() {
        int count = components.size();
        if (budget != null) count++;
        if (minimumRamGb != null) count++;
        if (minimumStorageGb != null) count++;
        if (storageKind != null) count++;
        return count;
    }
    public Rank getMinimumRank() { return minimumRank; }
    public Long getBudget() { return budget; }
    public Integer getMinimumRamGb() { return minimumRamGb; }
    public Integer getMinimumStorageGb() { return minimumStorageGb; }
    public StorageKind getStorageKind() { return storageKind; }
    public Map<ComponentCategory, Component> getComponents() { return components; }
}
