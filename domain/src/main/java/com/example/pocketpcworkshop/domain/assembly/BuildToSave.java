package com.example.pocketpcworkshop.domain.assembly;

import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase;
import java.util.*;
/** Created only from a complete, validated immutable recipe. Database storage must also check ownership/availability. */
public final class BuildToSave {
    private final String id, ownerId;
    private final Rank rank;
    private final Map<ComponentCategory, OwnedComponent> parts;
    private BuildToSave(String id, String ownerId, Rank rank, Map<ComponentCategory, OwnedComponent> parts) {
        this.id = Objects.requireNonNull(id); this.ownerId = Objects.requireNonNull(ownerId); this.rank = rank;
        this.parts = Collections.unmodifiableMap(new EnumMap<>(parts));
    }
    public static BuildToSave create(String id, String ownerId, Map<ComponentCategory, OwnedComponent> parts, CheckBuildUseCase check) {
        Set<String> instances = new HashSet<>();
        Map<ComponentCategory, Component> components = new EnumMap<>(ComponentCategory.class);
        for (Map.Entry<ComponentCategory, OwnedComponent> part : parts.entrySet()) {
            if (!instances.add(part.getValue().getInstanceId())) throw new IllegalArgumentException("Duplicate instance");
            components.put(part.getKey(), part.getValue().getComponent());
        }
        BuildCheck result = check.execute(components);
        if (!result.isCompatible()) throw new IllegalArgumentException("Incompatible or incomplete build");
        return new BuildToSave(id, ownerId, result.getRank(), parts);
    }
    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public Rank getRank() { return rank; }
    public Map<ComponentCategory, OwnedComponent> getParts() { return parts; }
}
