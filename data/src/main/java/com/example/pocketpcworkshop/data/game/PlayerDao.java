package com.example.pocketpcworkshop.data.game;

import androidx.room.*;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import java.util.List;
import com.example.pocketpcworkshop.domain.assembly.BuildToSave;
import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import java.util.Map;
@Dao
public abstract class PlayerDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE) protected abstract long insertPlayer(PlayerEntity player);
    @Insert protected abstract void insertInventory(InventoryEntity item);
    @Query("SELECT * FROM player_accounts WHERE ownerId = :ownerId")
    public abstract PlayerEntity player(String ownerId);
    @Query("SELECT i.* FROM inventory_entries i WHERE i.ownerId = :ownerId AND NOT EXISTS (SELECT 1 FROM build_parts b WHERE b.ownerId = i.ownerId AND b.offerId = i.offerId) ORDER BY purchasedAt DESC, offerId")
    public abstract List<InventoryEntity> inventory(String ownerId);
    @Query("SELECT COUNT(*) FROM inventory_entries WHERE ownerId = :ownerId AND offerId = :offerId")
    protected abstract int purchased(String ownerId, String offerId);
    @Query("UPDATE player_accounts SET balance = balance - :price WHERE ownerId = :ownerId AND balance >= :price")
    protected abstract int debit(String ownerId, long price);

    @Query("SELECT * FROM saved_builds WHERE ownerId = :ownerId ORDER BY number DESC")
    public abstract List<SavedBuildEntity> builds(String ownerId);
    @Query("SELECT * FROM saved_builds WHERE ownerId = :ownerId AND buildId = :id")
    protected abstract SavedBuildEntity build(String ownerId, String id);
    @Query("SELECT COALESCE(MAX(number), 0) + 1 FROM saved_builds WHERE ownerId = :ownerId")
    protected abstract long nextBuildNumber(String ownerId);
    @Query("SELECT b.buildId, b.category, i.offerId, i.componentId, i.paidPrice, i.purchasedAt FROM build_parts b JOIN inventory_entries i ON i.ownerId=b.ownerId AND i.offerId=b.offerId WHERE b.ownerId=:ownerId")
    protected abstract List<StoredBuildPart> buildParts(String ownerId);
    @Query("SELECT i.* FROM inventory_entries i WHERE i.ownerId=:ownerId AND i.offerId=:offerId AND NOT EXISTS (SELECT 1 FROM build_parts b WHERE b.ownerId=i.ownerId AND b.offerId=i.offerId)")
    protected abstract InventoryEntity freePart(String ownerId, String offerId);
    @Insert protected abstract void insertBuild(SavedBuildEntity build);
    @Insert protected abstract void insertBuildPart(BuildPartEntity part);

    public static final class Snapshot {
        public final PlayerEntity player;
        public final List<InventoryEntity> inventory;
        public final List<SavedBuildEntity> builds;
        public final List<StoredBuildPart> buildParts;
        Snapshot(PlayerEntity player, List<InventoryEntity> inventory, List<SavedBuildEntity> builds, List<StoredBuildPart> buildParts) {
            this.player = player; this.inventory = inventory; this.builds = builds; this.buildParts = buildParts;
        }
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
    @Transaction public Snapshot saveBuild(BuildToSave recipe) {
        String ownerId = recipe.getOwnerId();
        if (build(ownerId, recipe.getId()) != null) return snapshot(ownerId);
        if (recipe.getParts().size() != ComponentCategory.values().length) throw new ComponentUnavailableException();
        for (Map.Entry<ComponentCategory, OwnedComponent> part : recipe.getParts().entrySet()) {
            InventoryEntity stored = freePart(ownerId, part.getValue().getInstanceId());
            if (stored == null || !stored.componentId.equals(part.getValue().getComponent().getId())) throw new ComponentUnavailableException();
        }
        insertBuild(new SavedBuildEntity(ownerId, recipe.getId(), nextBuildNumber(ownerId), System.currentTimeMillis(), recipe.getRank().name()));
        for (Map.Entry<ComponentCategory, OwnedComponent> part : recipe.getParts().entrySet()) {
            insertBuildPart(new BuildPartEntity(ownerId, recipe.getId(), part.getKey().name(), part.getValue().getInstanceId()));
        }
        return snapshot(ownerId);
    }
    private Snapshot snapshot(String ownerId) { return new Snapshot(player(ownerId), inventory(ownerId), builds(ownerId), buildParts(ownerId)); }
}
