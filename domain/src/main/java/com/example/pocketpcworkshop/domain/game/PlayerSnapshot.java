package com.example.pocketpcworkshop.domain.game;

import java.util.*;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
/** One consistent account snapshot. Each purchased copy has its own instance ID. */
public final class PlayerSnapshot {
    private final String ownerId;
    private final long balance;
    private final List<OwnedComponent> inventory;
    private final List<PcBuild> builds;
    public PlayerSnapshot(String ownerId, long balance, List<OwnedComponent> inventory) {
        this(ownerId, balance, inventory, Collections.emptyList());
    }
    public PlayerSnapshot(String ownerId, long balance, List<OwnedComponent> inventory, List<PcBuild> builds) {
        this.builds = Collections.unmodifiableList(new ArrayList<>(builds));
        this.ownerId = ownerId; this.balance = balance;
        this.inventory = Collections.unmodifiableList(new ArrayList<>(inventory));
    }
    public List<PcBuild> getBuilds() { return builds; }
    public String getOwnerId() { return ownerId; }
    public long getBalance() { return balance; }
    public List<OwnedComponent> getInventory() { return inventory; }
}
