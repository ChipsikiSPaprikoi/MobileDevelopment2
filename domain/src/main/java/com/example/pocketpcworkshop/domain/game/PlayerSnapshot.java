package com.example.pocketpcworkshop.domain.game;

import java.util.*;
import com.example.pocketpcworkshop.domain.orders.CustomerOrder;
import com.example.pocketpcworkshop.domain.progression.PlayerProgress;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
/** One consistent account snapshot. Each purchased copy has its own instance ID. */
public final class PlayerSnapshot {
    private final String ownerId;
    private final long balance;
    private final List<OwnedComponent> inventory;
    private final List<PcBuild> builds;
    private final PlayerProgress progress;
    private final List<CustomerOrder> orders;
    public PlayerSnapshot(String ownerId, long balance, List<OwnedComponent> inventory) {
        this(ownerId, balance, inventory, Collections.emptyList());
    }
    public PlayerSnapshot(String ownerId, long balance, List<OwnedComponent> inventory, List<PcBuild> builds) {
        this(ownerId,balance,inventory,builds,new PlayerProgress(0),Collections.emptyList());
    }
    public PlayerSnapshot(String ownerId,long balance,List<OwnedComponent> inventory,List<PcBuild> builds,PlayerProgress progress,List<CustomerOrder> orders) {
        this.progress=Objects.requireNonNull(progress); this.orders=Collections.unmodifiableList(new ArrayList<>(orders));
        this.builds = Collections.unmodifiableList(new ArrayList<>(builds));
        this.ownerId = ownerId; this.balance = balance;
        this.inventory = Collections.unmodifiableList(new ArrayList<>(inventory));
    }
    public PlayerProgress getProgress() { return progress; }
    public List<CustomerOrder> getOrders() { return orders; }
    public CustomerOrder findOrder(String id) { for(CustomerOrder order:orders) if(order.getId().equals(id)) return order; return null; }
    public PcBuild findBuild(String id) { for(PcBuild build:builds) if(build.getId().equals(id)) return build; return null; }
    public List<PcBuild> getBuilds() { return builds; }
    public String getOwnerId() { return ownerId; }
    public long getBalance() { return balance; }
    public List<OwnedComponent> getInventory() { return inventory; }
}
