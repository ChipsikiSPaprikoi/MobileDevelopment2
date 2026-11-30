package com.example.pocketpcworkshop.data.game;

import android.content.Context;
import android.util.Log;
import androidx.room.Room;
import com.example.pocketpcworkshop.data.orders.CatalogOrderTemplates;
import com.example.pocketpcworkshop.domain.assembly.BuildToSave;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.orders.SaleCommand;
import com.example.pocketpcworkshop.domain.repository.*;
import com.example.pocketpcworkshop.domain.usecase.orders.GenerateOrderUseCase;
import java.util.Random;
import java.util.concurrent.*;
/** Local transactional storage partitioned by Firebase UID. */
public final class RoomGameRepository implements GameRepository {
    private final PlayerDatabase database;
    private final CatalogRepository catalog;
    private final Executor executor;
    private final PlayerSnapshotMapper mapper;
    private OrderStore orders;
    private final GenerateOrderUseCase customGenerator;
    public static RoomGameRepository create(Context context,CatalogRepository catalog) {
        PlayerDatabase database=Room.databaseBuilder(context.getApplicationContext(),PlayerDatabase.class,"player-game.db")
                .addMigrations(PlayerDatabase.MIGRATION_1_2,PlayerDatabase.MIGRATION_2_3,PlayerDatabase.MIGRATION_3_4).build();
        return new RoomGameRepository(database,catalog,Executors.newSingleThreadExecutor());
    }
    public RoomGameRepository(PlayerDatabase database,CatalogRepository catalog,Executor executor) {
        this(database,catalog,executor,null);
    }
    public RoomGameRepository(PlayerDatabase database,CatalogRepository catalog,Executor executor,GenerateOrderUseCase generate) {
        this.database=database;this.catalog=catalog;this.executor=executor;
        mapper=new PlayerSnapshotMapper(catalog);customGenerator=generate;
    }
    @Override public void load(String ownerId,GameCallback callback) { run(ownerId,() -> database.players().load(ownerId),callback); }
    @Override public void purchase(MarketOffer offer,GameCallback callback) {
        run(offer.getOwnerId(),() -> {
            Component part=catalog.findComponent(offer.getComponent().getId());
            if(part==null) throw new GameRuleException(GameError.EMPTY_CATALOG);
            return database.players().buy(new InventoryEntity(offer.getOwnerId(),offer.getId(),part.getId(),offer.getPrice(),System.currentTimeMillis()),part.getRank());
        },callback);
    }
    @Override public void saveBuild(BuildToSave recipe,GameCallback callback) { run(recipe.getOwnerId(),() -> database.players().saveBuild(recipe),callback); }
    @Override public void sellBuild(SaleCommand sale,GameCallback callback) { run(sale.getOwnerId(),() -> orders.sell(sale),callback); }
    private void run(String ownerId,Callable<PlayerDao.Snapshot> operation,GameCallback callback) {
        catalog.load(new CatalogLoadCallback() {
            @Override public void onLoaded() { runLoaded(ownerId,operation,callback); }
            @Override public void onFailure() { callback.onFailure(GameError.EMPTY_CATALOG); }
        });
    }
    private void runLoaded(String ownerId,Callable<PlayerDao.Snapshot> operation,GameCallback callback) {
        executor.execute(() -> {
            PlayerSnapshot snapshot;
            try {
                if (orders == null) orders = new OrderStore(database.players(),mapper,
                        customGenerator != null ? customGenerator : new GenerateOrderUseCase(CatalogOrderTemplates.create(catalog),new Random()));
                snapshot=database.runInTransaction(() -> {
                    if(operation.call()==null) throw new GameRuleException(GameError.NOT_ENOUGH_COINS);
                    orders.ensurePool(ownerId);
                    return mapper.map(database.players().load(ownerId));
                });
            } catch(ComponentUnavailableException conflict) { callback.onFailure(GameError.COMPONENT_UNAVAILABLE);return;
            } catch(GameRuleException rejected) { callback.onFailure(rejected.error);return;
            } catch(Exception error) { Log.e("PlayerStorage","Unable to read or update player data",error);callback.onFailure(GameError.STORAGE);return; }
            callback.onSuccess(snapshot);
        });
    }
}
