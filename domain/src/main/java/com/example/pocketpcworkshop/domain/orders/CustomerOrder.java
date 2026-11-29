package com.example.pocketpcworkshop.domain.orders;

import java.util.Objects;
public final class CustomerOrder {
    private final String id, ownerId;
    private final long number, experienceReward;
    private final OrderRequirements requirements;
    private final OrderReceipt receipt;
    public CustomerOrder(String id, String ownerId, long number, OrderRequirements requirements, long experienceReward, OrderReceipt receipt) {
        if (number <= 0 || experienceReward <= 0) throw new IllegalArgumentException("Invalid order");
        this.id = Objects.requireNonNull(id); this.ownerId = Objects.requireNonNull(ownerId); this.number = number;
        this.requirements = Objects.requireNonNull(requirements); this.experienceReward = experienceReward; this.receipt = receipt;
    }
    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public long getNumber() { return number; }
    public long getExperienceReward() { return experienceReward; }
    public OrderRequirements getRequirements() { return requirements; }
    public OrderReceipt getReceipt() { return receipt; }
    public boolean isCompleted() { return receipt != null; }
}
