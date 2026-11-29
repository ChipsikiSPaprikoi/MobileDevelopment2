package com.example.pocketpcworkshop.domain.orders;

import java.util.Objects;
public final class SaleCommand {
    private final String ownerId, orderId, buildId;
    public SaleCommand(String ownerId,String orderId,String buildId) { this.ownerId=Objects.requireNonNull(ownerId); this.orderId=Objects.requireNonNull(orderId); this.buildId=Objects.requireNonNull(buildId); }
    public String getOwnerId() { return ownerId; }
    public String getOrderId() { return orderId; }
    public String getBuildId() { return buildId; }
}
