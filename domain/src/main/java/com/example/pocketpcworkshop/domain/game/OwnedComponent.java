package com.example.pocketpcworkshop.domain.game;

import com.example.pocketpcworkshop.domain.model.Component;
public final class OwnedComponent {
    private final String instanceId;
    private final Component component;
    private final long paidPrice, purchasedAt;
    public OwnedComponent(String instanceId, Component component, long paidPrice, long purchasedAt) {
        this.instanceId = instanceId; this.component = component;
        this.paidPrice = paidPrice; this.purchasedAt = purchasedAt;
    }
    public String getInstanceId() { return instanceId; }
    public Component getComponent() { return component; }
    public long getPaidPrice() { return paidPrice; }
    public long getPurchasedAt() { return purchasedAt; }
}
