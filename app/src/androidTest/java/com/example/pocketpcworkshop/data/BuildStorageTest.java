package com.example.pocketpcworkshop.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.pocketpcworkshop.data.game.*;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase;
import com.example.pocketpcworkshop.testing.BuildTestParts;
import org.junit.*;
import org.junit.runner.RunWith;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class BuildStorageTest {
    private Context context;
    private PlayerDatabase db;
    private String name;
    @Before public void open() {
        context=ApplicationProvider.getApplicationContext(); name="build-test-"+UUID.randomUUID()+".db";
        db=Room.databaseBuilder(context,PlayerDatabase.class,name).addMigrations(PlayerDatabase.MIGRATION_1_2,PlayerDatabase.MIGRATION_2_3,PlayerDatabase.MIGRATION_3_4).build();
    }
    @After public void close() { db.close(); context.deleteDatabase(name); }
    private Map<ComponentCategory,OwnedComponent> seed(String owner) {
        Map<ComponentCategory,OwnedComponent> selected=BuildTestParts.owned(BuildTestParts.compatible());
        for (OwnedComponent item:selected.values()) assertNotNull(db.players().buy(new InventoryEntity(owner,item.getInstanceId(),item.getComponent().getId(),1000,1),com.example.pocketpcworkshop.domain.model.Rank.C));
        return selected;
    }
    private BuildToSave recipe(String owner,String id,Map<ComponentCategory,OwnedComponent> selected) {
        return BuildToSave.create(id,owner,selected,new CheckBuildUseCase());
    }
    @Test public void saveIsAtomicIdempotentScopedAndPersistentWithOriginalPurchaseReceipts() {
        Map<ComponentCategory,OwnedComponent> a=seed("a"), b=seed("b");
        db.players().saveBuild(recipe("a","build",a));
        assertEquals(291000,db.players().load("a").player.balance); assertTrue(db.players().inventory("a").isEmpty());
        assertEquals(9,db.players().inventory("b").size()); assertTrue(db.players().builds("b").isEmpty());
        db.players().saveBuild(recipe("a","build",a)); assertEquals(1,db.players().builds("a").size());
        OwnedComponent cpu=a.get(ComponentCategory.CPU);
        db.players().buy(new InventoryEntity("a",cpu.getInstanceId(),cpu.getComponent().getId(),1000,1),com.example.pocketpcworkshop.domain.model.Rank.C);
        assertEquals(291000,db.players().load("a").player.balance); assertTrue(db.players().inventory("a").isEmpty());
        assertThrows(RuntimeException.class, () -> db.players().saveBuild(recipe("a","another",a)));
        db.close(); db=Room.databaseBuilder(context,PlayerDatabase.class,name).build();
        assertEquals(1,db.players().builds("a").size()); assertEquals(9,db.players().load("a").buildParts.size());
        db.players().saveBuild(recipe("b","build",b)); assertEquals(1,db.players().builds("b").get(0).number);
        assertEquals(291000,db.players().load("b").player.balance);
    }
    @Test public void failedPartInsertRollsBackBuildAndLeavesAllPartsFree() {
        Map<ComponentCategory,OwnedComponent> selected=seed("a");
        db.getOpenHelper().getWritableDatabase().execSQL("CREATE TRIGGER fail_build_part BEFORE INSERT ON build_parts WHEN NEW.category='RAM' BEGIN SELECT RAISE(ABORT, 'test rollback'); END");
        assertThrows(android.database.SQLException.class, () -> db.players().saveBuild(recipe("a","one",selected)));
        assertTrue(db.players().builds("a").isEmpty()); assertEquals(9,db.players().inventory("a").size());
        assertEquals(291000,db.players().player("a").balance);
    }
    @Test public void ownerCannotUseOtherAccountsPartsAndConcurrentSavesCannotDuplicateInstances() throws Exception {
        Map<ComponentCategory,OwnedComponent> selected=seed("a"); db.players().load("b");
        assertThrows(RuntimeException.class, () -> db.players().saveBuild(recipe("b","stolen",selected)));
        ExecutorService workers=Executors.newFixedThreadPool(2);
        try {
            List<Callable<Boolean>> calls=Arrays.asList(() -> attempt(recipe("a","one",selected)), () -> attempt(recipe("a","two",selected)));
            int successes=0; for (Future<Boolean> result:workers.invokeAll(calls)) if (result.get()) successes++;
            assertEquals(1,successes); assertEquals(1,db.players().builds("a").size());
            assertEquals(9,db.players().load("a").buildParts.size()); assertTrue(db.players().inventory("a").isEmpty());
        } finally { workers.shutdownNow(); }
    }
    private boolean attempt(BuildToSave build) { try { db.players().saveBuild(build); return true; } catch (RuntimeException conflict) { return false; } }
    @Test public void migratesExistingVersionOneWithoutResettingMoneyOrPurchases() {
        db.close(); context.deleteDatabase(name);
        try (SQLiteDatabase old=context.openOrCreateDatabase(name,Context.MODE_PRIVATE,null)) {
            old.execSQL("CREATE TABLE player_accounts (ownerId TEXT NOT NULL PRIMARY KEY, balance INTEGER NOT NULL)");
            old.execSQL("CREATE TABLE inventory_entries (ownerId TEXT NOT NULL, offerId TEXT NOT NULL, componentId TEXT NOT NULL, paidPrice INTEGER NOT NULL, purchasedAt INTEGER NOT NULL, PRIMARY KEY(ownerId,offerId), FOREIGN KEY(ownerId) REFERENCES player_accounts(ownerId) ON DELETE CASCADE)");
            old.execSQL("CREATE TABLE room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
            old.execSQL("INSERT INTO room_master_table VALUES(42,'efbfa4c1a6cc305c98a21feac67145e8')");
            old.execSQL("INSERT INTO player_accounts VALUES('existing',43210)");
            old.execSQL("INSERT INTO inventory_entries VALUES('existing','old-offer','amd-ryzen-3-4100',4800,123)");
            old.setVersion(1);
        }
        db=Room.databaseBuilder(context,PlayerDatabase.class,name).addMigrations(PlayerDatabase.MIGRATION_1_2,PlayerDatabase.MIGRATION_2_3,PlayerDatabase.MIGRATION_3_4).build();
        PlayerDao.Snapshot restored=db.players().load("existing");
        assertEquals(43210,restored.player.balance); assertEquals(1,restored.inventory.size());
        assertEquals("old-offer",restored.inventory.get(0).offerId); assertTrue(restored.builds.isEmpty());
        assertEquals(300000,db.players().load("new").player.balance);
    }
}
