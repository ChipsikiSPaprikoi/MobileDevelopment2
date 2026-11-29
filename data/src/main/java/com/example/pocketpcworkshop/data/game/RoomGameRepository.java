package com.example.pocketpcworkshop.data.game;

import android.content.Context;
import android.util.Log;
import androidx.room.Room;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.Component;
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
                "player-game.db").build();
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
                snapshot = new PlayerSnapshot(stored.player.ownerId, stored.player.balance, items);
            } catch (Exception error) {
                Log.e("PlayerStorage", "Unable to read or update player data", error);
                callback.onFailure(GameError.STORAGE); return;
            }
            callback.onSuccess(snapshot);
        });
    }
}
