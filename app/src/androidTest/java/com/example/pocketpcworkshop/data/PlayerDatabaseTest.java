package com.example.pocketpcworkshop.data;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import android.content.Context;
import com.example.pocketpcworkshop.data.game.*;
import org.junit.*;
import org.junit.runner.RunWith;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class PlayerDatabaseTest {
    private Context context;
    private PlayerDatabase db;
    private String name;
    @Before public void open() {
        context = ApplicationProvider.getApplicationContext(); name = "test-game-"+UUID.randomUUID()+".db";
        db = Room.databaseBuilder(context, PlayerDatabase.class, name).build();
    }
    @After public void close() { db.close(); context.deleteDatabase(name); }
    @Test public void grantIsOncePerUidAndPurchasesPersistAcrossDatabaseReopen() {
        assertEquals(300000, db.players().load("a").player.balance);
        assertEquals(300000, db.players().load("b").player.balance);
        assertEquals(299100, db.players().buy(item("a", "one", 900),com.example.pocketpcworkshop.domain.model.Rank.C).player.balance);
        assertEquals(299100, db.players().buy(item("a", "one", 900),com.example.pocketpcworkshop.domain.model.Rank.C).player.balance);
        db.players().buy(item("a", "two", 900),com.example.pocketpcworkshop.domain.model.Rank.C); // Same component, two distinct copies.
        db.close(); db = Room.databaseBuilder(context, PlayerDatabase.class, name).build();
        PlayerDao.Snapshot a = db.players().load("a"), b = db.players().load("b");
        assertEquals(298200, a.player.balance); assertEquals(2, a.inventory.size());
        assertNotEquals(a.inventory.get(0).offerId, a.inventory.get(1).offerId);
        assertEquals(300000, b.player.balance); assertTrue(b.inventory.isEmpty());
    }
    @Test public void insufficientFundsAndFailedInventoryInsertNeverDeductMoney() {
        db.players().load("a");
        assertNull(db.players().buy(item("a", "expensive", 300001),com.example.pocketpcworkshop.domain.model.Rank.C));
        assertEquals(300000, db.players().player("a").balance); assertTrue(db.players().inventory("a").isEmpty());
        db.getOpenHelper().getWritableDatabase().execSQL("CREATE TRIGGER reject_item BEFORE INSERT ON inventory_entries BEGIN SELECT RAISE(ABORT, 'test rollback'); END");
        try { db.players().buy(item("a", "fail", 900),com.example.pocketpcworkshop.domain.model.Rank.C); fail("Expected storage failure"); }
        catch (android.database.SQLException expected) { }
        assertEquals(300000, db.players().player("a").balance); assertTrue(db.players().inventory("a").isEmpty());
    }
    @Test public void concurrentPurchasesCannotOverdrawAndRepeatedOffersChargeOnce() throws Exception {
        db.players().load("a");
        ExecutorService workers = Executors.newFixedThreadPool(4);
        try {
            List<Callable<PlayerDao.Snapshot>> tasks = new ArrayList<>();
            for (int i = 0; i < 8; i++) { final String id = "offer-"+i; tasks.add(() -> db.players().buy(item("a", id, 90000),com.example.pocketpcworkshop.domain.model.Rank.C)); }
            for (Future<PlayerDao.Snapshot> result : workers.invokeAll(tasks)) result.get();
            assertEquals(30000, db.players().player("a").balance); assertEquals(3, db.players().inventory("a").size());
            tasks.clear();
            for (int i = 0; i < 8; i++) tasks.add(() -> db.players().buy(item("b", "same", 900),com.example.pocketpcworkshop.domain.model.Rank.C));
            for (Future<PlayerDao.Snapshot> result : workers.invokeAll(tasks)) result.get();
            assertEquals(299100, db.players().player("b").balance); assertEquals(1, db.players().inventory("b").size());
        } finally { workers.shutdownNow(); }
    }
    private static InventoryEntity item(String owner, String id, long price) {
        return new InventoryEntity(owner, id, "cpu-ryzen-5-5600", price, System.currentTimeMillis());
    }
}
