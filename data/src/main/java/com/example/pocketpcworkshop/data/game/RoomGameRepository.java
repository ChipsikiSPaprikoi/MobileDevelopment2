package com.example.pocketpcworkshop.data.game;

import android.content.Context;
import android.util.Log;
import androidx.room.Room;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.model.Rank;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.repository.*;
import java.util.*;
import java.util.concurrent.*;
/** All account data is local to this installation, partitioned by Firebase UID. */
public final class RoomGameRepository implements GameRepository {
    private final PlayerDatabase database;
    private final CatalogRepository catalog;
    private final Executor executor;
    public static RoomGameRepository create(Context context, CatalogRepository catalog) {
        PlayerDatabase database = Room.databaseBuilder(context.getApplicationContext(), PlayerDatabase.class,
                "player-game.db").addMigrations(PlayerDatabase.MIGRATION_1_2).build();
        return new RoomGameRepository(database, catalog, Executors.newSingleThreadExecutor());
    }
    public RoomGameRepository(PlayerDatabase database, CatalogRepository catalog, Executor executor) {
        this.database = database; this.catalog = catalog; this.executor = executor;
    }
    @Override public void load(String ownerId, GameCallback callback) {
        run(() -> database.players().load(ownerId), callback);
    }
    @Override public void purchase(MarketOffer offer, GameCallback callback) {
        run(() -> database.players().buy(new InventoryEntity(offer.getOwnerId(), offer.getId(),
                offer.getComponent().getId(), offer.getPrice(), System.currentTimeMillis())), callback);
    }
    @Override public void saveBuild(BuildToSave recipe, GameCallback callback) {
        run(() -> database.players().saveBuild(recipe), callback);
    }
    private void run(Callable<PlayerDao.Snapshot> operation, GameCallback callback) {
        executor.execute(() -> {
            PlayerSnapshot snapshot;
            try {
                PlayerDao.Snapshot stored = operation.call();
                if (stored == null) { callback.onFailure(GameError.NOT_ENOUGH_COINS); return; }
                List<OwnedComponent> items = new ArrayList<>();
                for (InventoryEntity item : stored.inventory) {
                    Component component = catalog.findComponent(item.componentId);
                    if (component == null) throw new IllegalStateException("Missing catalog component: " + item.componentId);
                    items.add(new OwnedComponent(item.offerId, component, item.paidPrice, item.purchasedAt));
                }
                List<PcBuild> builds = new ArrayList<>();
                for (SavedBuildEntity saved : stored.builds) {
                    Map<ComponentCategory, OwnedComponent> parts = new EnumMap<>(ComponentCategory.class);
                    for (StoredBuildPart part : stored.buildParts) {
                        if (!saved.buildId.equals(part.buildId)) continue;
                        Component component = catalog.findComponent(part.componentId);
                        if (component == null) throw new IllegalStateException("Missing saved build component: " + part.componentId);
                        parts.put(ComponentCategory.valueOf(part.category), new OwnedComponent(part.offerId, component, part.paidPrice, part.purchasedAt));
                    }
                    if (parts.size() != ComponentCategory.values().length) throw new IllegalStateException("Incomplete saved build");
                    builds.add(new PcBuild(saved.buildId, saved.ownerId, saved.number, saved.createdAt, Rank.valueOf(saved.rank), parts));
                }
                snapshot = new PlayerSnapshot(stored.player.ownerId, stored.player.balance, items, builds);
            } catch (ComponentUnavailableException conflict) {
                callback.onFailure(GameError.COMPONENT_UNAVAILABLE); return;
            } catch (Exception error) {
                Log.e("PlayerStorage", "Unable to read or update player data", error);
                callback.onFailure(GameError.STORAGE); return;
            }
            callback.onSuccess(snapshot);
        });
    }
}
