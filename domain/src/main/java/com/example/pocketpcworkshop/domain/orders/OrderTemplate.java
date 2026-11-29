package com.example.pocketpcworkshop.domain.orders;

import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase;
import java.util.*;
/** A feasible reference PC. Optional order constraints are derived from this same configuration. */
public final class OrderTemplate {
    private final Rank rank;
    private final Map<ComponentCategory, Component> parts;
    public OrderTemplate(Rank rank, Map<ComponentCategory, Component> parts) {
        com.example.pocketpcworkshop.domain.assembly.BuildCheck checked = new CheckBuildUseCase().execute(parts);
        if (!checked.isCompatible() || checked.getRank().ordinal() < rank.ordinal()
                || parts.values().stream().anyMatch(p -> p.getRank().ordinal() > rank.ordinal())) throw new IllegalArgumentException("Unfulfillable order template: " + rank);
        this.rank = rank; this.parts = Collections.unmodifiableMap(new EnumMap<>(parts));
    }
    public Rank getRank() { return rank; }
    public Map<ComponentCategory, Component> getParts() { return parts; }
    public long getMarketValue() { long sum=0; for (Component part:parts.values()) sum=Math.addExact(sum,part.getMarketPrice()); return sum; }
}
