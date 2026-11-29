package com.example.pocketpcworkshop.data.game;

import androidx.room.*;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import java.util.List;
@Dao
public abstract class PlayerDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE) protected abstract long insertPlayer(PlayerEntity player);
    @Insert protected abstract void insertInventory(InventoryEntity item);
    @Query("SELECT * FROM player_accounts WHERE ownerId = :ownerId")
    public abstract PlayerEntity player(String ownerId);
    @Query("SELECT * FROM inventory_entries WHERE ownerId = :ownerId ORDER BY purchasedAt DESC, offerId")
    public abstract List<InventoryEntity> inventory(String ownerId);
    @Query("SELECT COUNT(*) FROM inventory_entries WHERE ownerId = :ownerId AND offerId = :offerId")
    protected abstract int purchased(String ownerId, String offerId);
    @Query("UPDATE player_accounts SET balance = balance - :price WHERE ownerId = :ownerId AND balance >= :price")
    protected abstract int debit(String ownerId, long price);

    public static final class Snapshot {
        public final PlayerEntity player;
        public final List<InventoryEntity> inventory;
        Snapshot(PlayerEntity player, List<InventoryEntity> inventory) { this.player = player; this.inventory = inventory; }
    }
    @Transaction public Snapshot load(String ownerId) {
        insertPlayer(new PlayerEntity(ownerId, GameRepository.STARTING_BALANCE));
        return snapshot(ownerId);
    }
    /** null means insufficient funds. A repeated offer returns the existing receipt without charging. */
    @Transaction public Snapshot buy(InventoryEntity item) {
        if (item.paidPrice <= 0) throw new IllegalArgumentException("Price must be positive");
        insertPlayer(new PlayerEntity(item.ownerId, GameRepository.STARTING_BALANCE));
        if (purchased(item.ownerId, item.offerId) != 0) return snapshot(item.ownerId);
        if (debit(item.ownerId, item.paidPrice) == 0) return null;
        insertInventory(item);
        return snapshot(item.ownerId);
    }
    private Snapshot snapshot(String ownerId) { return new Snapshot(player(ownerId), inventory(ownerId)); }
}
