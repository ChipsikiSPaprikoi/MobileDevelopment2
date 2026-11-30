package com.example.pocketpcworkshop.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.pocketpcworkshop.data.catalog.*;
import com.example.pocketpcworkshop.data.game.*;
import com.example.pocketpcworkshop.data.orders.CatalogOrderTemplates;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.repository.*;
import com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase;
import com.example.pocketpcworkshop.domain.usecase.orders.GenerateOrderUseCase;
import java.util.*;
import java.util.concurrent.*;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class OrderStorageTest {
    private Context context;private PlayerDatabase db;private CatalogRepository catalog;private RoomGameRepository repository;private String name;
    @Before public void open() throws Exception {
        context=ApplicationProvider.getApplicationContext();catalog=new LocalCatalogRepository(new CatalogAssetDataSource(context.getAssets()).load());
        name="orders-"+UUID.randomUUID()+".db";reopen();
    }
    private void reopen() {
        db=Room.databaseBuilder(context,PlayerDatabase.class,name).addMigrations(PlayerDatabase.MIGRATION_1_2,PlayerDatabase.MIGRATION_2_3,PlayerDatabase.MIGRATION_3_4).build();
        repository=new RoomGameRepository(db,catalog,Runnable::run,new GenerateOrderUseCase(CatalogOrderTemplates.create(catalog),new Random(3)));
    }
    @After public void close() { db.close();context.deleteDatabase(name); }
    private static class Result implements GameCallback {
        PlayerSnapshot player;GameError error;
        public void onSuccess(PlayerSnapshot player) { this.player=player; }
        public void onFailure(GameError error) { this.error=error; }
    }
    private PlayerSnapshot load(String owner) { Result result=new Result();repository.load(owner,result);assertNull(result.error);assertNotNull(result.player);return result.player; }
    private PcBuild seedBuild(String owner,String id) {
        load(owner);Map<ComponentCategory,OwnedComponent> parts=new EnumMap<>(ComponentCategory.class);
        CatalogOrderTemplates.create(catalog).get(0).getParts().forEach((slot,part)->{
            String instance=UUID.randomUUID().toString();Result result=new Result();repository.purchase(new MarketOffer(instance,owner,part,100),result);assertNull(result.error);
            parts.put(slot,new OwnedComponent(instance,part,100,1));
        });
        Result result=new Result();repository.saveBuild(BuildToSave.create(id,owner,parts,new CheckBuildUseCase()),result);assertNull(result.error);return result.player.findBuild(id);
    }
    private Result sell(String owner,String order,String build) { Result result=new Result();repository.sellBuild(new SaleCommand(owner,order,build),result);return result; }
    @Test public void salePaysMarketValueOnceAddsExperienceRefillsThreeAndKeepsSoldPartsInstalledAfterReopen() {
        PcBuild build=seedBuild("a","pc");PlayerSnapshot before=load("a");CustomerOrder order=before.getOrders().get(0);
        assertEquals(3,before.getOrders().size());long payout=SalePrice.forMarketValue(build.getMarketValue());
        assertNotEquals(945,payout);Result sold=sell("a",order.getId(),build.getId());assertNull(sold.error);
        assertEquals(before.getBalance()+payout,sold.player.getBalance());assertEquals(60,sold.player.getProgress().getTotalExperience());
        assertTrue(sold.player.getBuilds().isEmpty());assertTrue(sold.player.getInventory().isEmpty());assertEquals(3,sold.player.getOrders().stream().filter(o->!o.isCompleted()).count());
        Result repeated=sell("a",order.getId(),build.getId());assertNull(repeated.error);assertEquals(sold.player.getBalance(),repeated.player.getBalance());assertEquals(4,repeated.player.getOrders().size());
        OwnedComponent cpu=build.getParts().get(ComponentCategory.CPU);Result receipt=new Result();repository.purchase(new MarketOffer(cpu.getInstanceId(),"a",cpu.getComponent(),100),receipt);
        assertEquals(sold.player.getBalance(),receipt.player.getBalance());assertTrue(receipt.player.getInventory().isEmpty());
        db.close();reopen();PlayerSnapshot restored=load("a");assertEquals(sold.player.getBalance(),restored.getBalance());assertTrue(restored.findOrder(order.getId()).isCompleted());
        assertEquals(60,restored.getProgress().getTotalExperience());assertTrue(restored.getBuilds().isEmpty());assertTrue(restored.getInventory().isEmpty());
        assertEquals(GameRepository.STARTING_BALANCE,load("b").getBalance());assertEquals(0,load("b").getProgress().getTotalExperience());
        assertEquals(GameError.ORDER_UNAVAILABLE,sell("b",order.getId(),build.getId()).error);
    }
    @Test public void purchaseUsesPersistedPlayerRankAndUnlockSaleImmediatelyOffersANewRankOrder() {
        load("a");Component locked=catalog.findComponent("amd-ryzen-5-5600");Result denied=new Result();
        repository.purchase(new MarketOffer("locked","a",locked,1),denied);assertEquals(GameError.RANK_LOCKED,denied.error);assertEquals(GameRepository.STARTING_BALANCE,load("a").getBalance());
        PcBuild build=seedBuild("a","pc");db.getOpenHelper().getWritableDatabase().execSQL("UPDATE player_accounts SET experience=940 WHERE ownerId='a'");
        PlayerSnapshot before=load("a");assertEquals(4,before.getProgress().getLevel());
        Result result=sell("a",before.getOrders().get(0).getId(),build.getId());assertNull(result.error);assertEquals(5,result.player.getProgress().getLevel());
        assertTrue(result.player.getOrders().stream().anyMatch(o->!o.isCompleted() && o.getRequirements().getMinimumRank()==Rank.B));
        Result allowed=new Result();repository.purchase(new MarketOffer("allowed","a",locked,1),allowed);assertNull(allowed.error);
    }
    @Test public void aFailedHistoryWriteRollsBackMoneyExperienceBuildAndPool() {
        PcBuild build=seedBuild("a","pc");PlayerSnapshot before=load("a");String order=before.getOrders().get(0).getId();
        db.getOpenHelper().getWritableDatabase().execSQL("CREATE TRIGGER reject_sale BEFORE UPDATE ON customer_orders BEGIN SELECT RAISE(ABORT,'rollback sale'); END");
        Result result=sell("a",order,build.getId());assertEquals(GameError.STORAGE,result.error);
        PlayerSnapshot unchanged=load("a");assertEquals(before.getBalance(),unchanged.getBalance());assertEquals(0,unchanged.getProgress().getTotalExperience());
        assertNotNull(unchanged.findBuild(build.getId()));assertFalse(unchanged.findOrder(order).isCompleted());assertEquals(3,unchanged.getOrders().size());assertTrue(unchanged.getInventory().isEmpty());
    }
    @Test public void concurrentSalesOfOneBuildCanCreditOnlyOneOrder() throws Exception {
        PcBuild build=seedBuild("a","pc");PlayerSnapshot before=load("a");List<CustomerOrder> orders=before.getOrders();
        // Both orders deliberately require just rank C; test storage concurrency independently of optional requirements.
        db.getOpenHelper().getWritableDatabase().execSQL("UPDATE customer_orders SET minimumRamGb=NULL,minimumStorageGb=NULL,storageKind=NULL WHERE ownerId='a'");
        ExecutorService workers=Executors.newFixedThreadPool(2);
        try {
            List<Callable<Result>> tasks=Arrays.asList(()->sell("a",orders.get(0).getId(),build.getId()),()->sell("a",orders.get(1).getId(),build.getId()));
            int successes=0;for(Future<Result> result:workers.invokeAll(tasks)) { Result sale=result.get();if(sale.error==null)successes++;else assertEquals(GameError.BUILD_UNAVAILABLE,sale.error); }
            assertEquals(1,successes);PlayerSnapshot after=load("a");assertEquals(before.getBalance()+SalePrice.forMarketValue(build.getMarketValue()),after.getBalance());assertEquals(60,after.getProgress().getTotalExperience());
        } finally { workers.shutdownNow(); }
    }
@Test public void activeLegacyRewardsUpdateAndActualBonusIsFrozenInHistory() {
    PcBuild build = seedBuild("a","pc");
    String orderId = load("a").getOrders().get(0).getId();
    db.getOpenHelper().getWritableDatabase().execSQL(
            "UPDATE customer_orders SET minimumRamGb=8,budget=?,experienceReward=60 WHERE orderId=?",new Object[]{SalePrice.forMarketValue(build.getMarketValue())+1000,orderId});
    PlayerSnapshot updated = load("a");
    assertEquals(120,updated.findOrder(orderId).getExperienceReward());
    assertEquals(0,updated.getProgress().getTotalExperience());
    assertEquals(120,db.players().orders("a").stream().filter(o->o.orderId.equals(orderId)).findFirst().get().experienceReward);
    Result sold = sell("a",orderId,build.getId());
    assertNull(sold.error);
    assertEquals(120,sold.player.getProgress().getTotalExperience());
    assertEquals(120,sold.player.findOrder(orderId).getReceipt().getExperience());
    assertEquals(2,sold.player.getProgress().getLevel());
    assertEquals(20,sold.player.getProgress().getExperienceInLevel());
    // Historical requirements/reward may come from an earlier version of the game.
    db.getOpenHelper().getWritableDatabase().execSQL(
            "UPDATE customer_orders SET experienceReward=60 WHERE orderId=?",new Object[]{orderId});
    db.close();reopen();
    PlayerSnapshot historical = load("a");
    assertEquals(60,historical.findOrder(orderId).getExperienceReward());
    assertEquals(60,historical.findOrder(orderId).getReceipt().getExperience());
    assertEquals(120,historical.getProgress().getTotalExperience());
    assertEquals(120,sell("a",orderId,build.getId()).player.getProgress().getTotalExperience());
}
@Test public void requirementsFailureDoesNotConsumeBuildOrGrantReward() {
        PcBuild build=seedBuild("a","pc");PlayerSnapshot before=load("a");String order=before.getOrders().get(0).getId();
        db.getOpenHelper().getWritableDatabase().execSQL("UPDATE customer_orders SET budget=1 WHERE orderId=?",new Object[]{order});
        assertEquals(GameError.ORDER_REQUIREMENTS,sell("a",order,build.getId()).error);PlayerSnapshot after=load("a");
        assertNotNull(after.findBuild(build.getId()));assertEquals(before.getBalance(),after.getBalance());assertEquals(0,after.getProgress().getTotalExperience());
    }
    @Test public void versionThreeMigrationPreservesProgressAndHistoryAndRepricesActiveBudgetsOnlyOnce() throws Exception {
        db.close();context.deleteDatabase(name);
        String schema;
        try (java.io.InputStream input=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("schemas/player-db-v3.json")) {
            java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();byte[] buffer=new byte[4096];int count;
            while((count=input.read(buffer))!=-1)bytes.write(buffer,0,count);
            schema=bytes.toString(java.nio.charset.StandardCharsets.UTF_8.name());
        }
        org.json.JSONObject definition=new org.json.JSONObject(schema).getJSONObject("database");
        try(SQLiteDatabase old=context.openOrCreateDatabase(name,Context.MODE_PRIVATE,null)) {
            org.json.JSONArray entities=definition.getJSONArray("entities");
            for(int i=0;i<entities.length();i++) {
                org.json.JSONObject entity=entities.getJSONObject(i);String table=entity.getString("tableName");
                old.execSQL(entity.getString("createSql").replace("${TABLE_NAME}",table));
                org.json.JSONArray indices=entity.optJSONArray("indices");
                if(indices!=null)for(int j=0;j<indices.length();j++)old.execSQL(indices.getJSONObject(j).getString("createSql").replace("${TABLE_NAME}",table));
            }
            old.execSQL("CREATE TABLE room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
            old.execSQL("INSERT INTO room_master_table VALUES(42,?)",new Object[]{definition.getString("identityHash")});
            old.execSQL("INSERT INTO player_accounts VALUES('a',123456,1000)");
            old.execSQL("INSERT INTO saved_builds VALUES('a','ready',7,123,'C',NULL)");
            CatalogOrderTemplates.create(catalog).get(0).getParts().forEach((slot,part)->{
                old.execSQL("INSERT INTO inventory_entries VALUES('a',?,?,100,123)",new Object[]{slot.name(),part.getId()});
                old.execSQL("INSERT INTO build_parts VALUES('a','ready',?,?)",new Object[]{slot.name(),slot.name()});
            });
            old.execSQL("INSERT INTO inventory_entries VALUES('a','free-cpu','amd-ryzen-3-4100',500,123)");
            old.execSQL("INSERT INTO customer_orders VALUES('a','pending',1,'C',90,40000,NULL,NULL,NULL,NULL,NULL,0,0,0,0,0)");
            old.execSQL("INSERT INTO customer_orders VALUES('a','done',2,'C',90,40000,NULL,NULL,NULL,'historical-pc','C',6,10000,10500,910,1234)");
            old.setVersion(3);
        }
        reopen();PlayerSnapshot restored=load("a");
        long expectedBudget=new GenerateOrderUseCase(CatalogOrderTemplates.create(catalog),new Random(1)).budgetForRank(Rank.C);
        assertTrue(expectedBudget>40000);assertEquals(Long.valueOf(expectedBudget),restored.findOrder("pending").getRequirements().getBudget());
        assertEquals(Long.valueOf(40000),restored.findOrder("done").getRequirements().getBudget());
        assertEquals(90,restored.findOrder("done").getReceipt().getExperience());assertEquals(10500,restored.findOrder("done").getReceipt().getCoins());
        assertEquals(123456,restored.getBalance());assertEquals(1000,restored.getProgress().getTotalExperience());
        assertEquals(9,restored.findBuild("ready").getParts().size());assertEquals(1,restored.getInventory().size());
        assertEquals(com.example.pocketpcworkshop.data.catalog.CatalogPriceBook.VERSION,db.players().player("a").priceBookVersion);
        db.getOpenHelper().getWritableDatabase().execSQL("UPDATE customer_orders SET budget=12345 WHERE orderId='pending'");
        db.close();reopen();assertEquals(Long.valueOf(12345),load("a").findOrder("pending").getRequirements().getBudget());
    }
    @Test public void versionTwoMigrationPreservesExistingBuildBalanceAndPurchaseOwnership() {
        db.close();context.deleteDatabase(name);Map<ComponentCategory,Component> parts=CatalogOrderTemplates.create(catalog).get(0).getParts();
        try(SQLiteDatabase old=context.openOrCreateDatabase(name,Context.MODE_PRIVATE,null)) {
            old.execSQL("CREATE TABLE player_accounts (ownerId TEXT NOT NULL PRIMARY KEY,balance INTEGER NOT NULL)");
            old.execSQL("CREATE TABLE inventory_entries (ownerId TEXT NOT NULL,offerId TEXT NOT NULL,componentId TEXT NOT NULL,paidPrice INTEGER NOT NULL,purchasedAt INTEGER NOT NULL,PRIMARY KEY(ownerId,offerId),FOREIGN KEY(ownerId) REFERENCES player_accounts(ownerId) ON DELETE CASCADE)");
            old.execSQL("CREATE TABLE saved_builds (ownerId TEXT NOT NULL,buildId TEXT NOT NULL,number INTEGER NOT NULL,createdAt INTEGER NOT NULL,rank TEXT NOT NULL,PRIMARY KEY(ownerId,buildId),FOREIGN KEY(ownerId) REFERENCES player_accounts(ownerId) ON DELETE CASCADE)");
            old.execSQL("CREATE UNIQUE INDEX index_saved_builds_ownerId_number ON saved_builds(ownerId,number)");
            old.execSQL("CREATE TABLE build_parts (ownerId TEXT NOT NULL,buildId TEXT NOT NULL,category TEXT NOT NULL,offerId TEXT NOT NULL,PRIMARY KEY(ownerId,buildId,category),FOREIGN KEY(ownerId,buildId) REFERENCES saved_builds(ownerId,buildId) ON DELETE CASCADE,FOREIGN KEY(ownerId,offerId) REFERENCES inventory_entries(ownerId,offerId) ON DELETE CASCADE)");
            old.execSQL("CREATE UNIQUE INDEX index_build_parts_ownerId_offerId ON build_parts(ownerId,offerId)");
            old.execSQL("CREATE TABLE room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");old.execSQL("INSERT INTO room_master_table VALUES(42,'f23fd94236835948cbdb33a1fbb98bdd')");
            old.execSQL("INSERT INTO player_accounts VALUES('a',12345)");old.execSQL("INSERT INTO saved_builds VALUES('a','old-pc',7,123,'C')");
            parts.forEach((slot,part)->{old.execSQL("INSERT INTO inventory_entries VALUES('a',?,?,100,123)",new Object[]{slot.name(),part.getId()});old.execSQL("INSERT INTO build_parts VALUES('a','old-pc',?,?)",new Object[]{slot.name(),slot.name()});});old.setVersion(2);
        }
        reopen();PlayerSnapshot restored=load("a");assertEquals(12345,restored.getBalance());assertEquals(0,restored.getProgress().getTotalExperience());
        assertEquals(7,restored.findBuild("old-pc").getNumber());assertEquals(9,restored.findBuild("old-pc").getParts().size());assertTrue(restored.getInventory().isEmpty());assertEquals(3,restored.getOrders().size());
    }
}
