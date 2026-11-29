package com.example.pocketpcworkshop.domain.game;

import com.example.pocketpcworkshop.domain.model.Component;
import java.util.Objects;
public final class MarketOffer {
    private final String id, ownerId;
    private final Component component;
    private final long price;
    public MarketOffer(String id, String ownerId, Component component, long price) {
        this.id = Objects.requireNonNull(id); this.ownerId = Objects.requireNonNull(ownerId);
        this.component = Objects.requireNonNull(component);
        if (price <= 0) throw new IllegalArgumentException("Price must be positive");
        this.price = price;
    }
    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public Component getComponent() { return component; }
    public long getPrice() { return price; }
}
