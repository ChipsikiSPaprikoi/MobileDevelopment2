package com.example.pocketpcworkshop.domain.game;

import java.util.*;
/** One consistent account snapshot. Each purchased copy has its own instance ID. */
public final class PlayerSnapshot {
    private final String ownerId;
    private final long balance;
    private final List<OwnedComponent> inventory;
    public PlayerSnapshot(String ownerId, long balance, List<OwnedComponent> inventory) {
        this.ownerId = ownerId; this.balance = balance;
        this.inventory = Collections.unmodifiableList(new ArrayList<>(inventory));
    }
    public String getOwnerId() { return ownerId; }
    public long getBalance() { return balance; }
    public List<OwnedComponent> getInventory() { return inventory; }
}
