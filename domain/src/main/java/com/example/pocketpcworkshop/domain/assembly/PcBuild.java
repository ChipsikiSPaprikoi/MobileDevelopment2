package com.example.pocketpcworkshop.domain.assembly;

import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.*;
import java.util.*;
public final class PcBuild {
    private final String id, ownerId;
    private final long number, createdAt;
    private final Rank rank;
    private final Map<ComponentCategory, OwnedComponent> parts;
    public PcBuild(String id, String ownerId, long number, long createdAt, Rank rank, Map<ComponentCategory, OwnedComponent> parts) {
        this.id = id; this.ownerId = ownerId; this.number = number; this.createdAt = createdAt; this.rank = rank;
        this.parts = Collections.unmodifiableMap(new EnumMap<>(parts));
    }
    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public long getNumber() { return number; }
    public long getCreatedAt() { return createdAt; }
    public Rank getRank() { return rank; }
    public Map<ComponentCategory, OwnedComponent> getParts() { return parts; }
}
