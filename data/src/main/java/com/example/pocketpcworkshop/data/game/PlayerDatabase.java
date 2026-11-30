package com.example.pocketpcworkshop.data.game;

import androidx.annotation.NonNull;
import androidx.room.*;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {PlayerEntity.class, InventoryEntity.class, SavedBuildEntity.class, BuildPartEntity.class, CustomerOrderEntity.class, OrderPartEntity.class}, version = 4, exportSchema = true)
public abstract class PlayerDatabase extends RoomDatabase {
    public abstract PlayerDao players();
    public static final Migration MIGRATION_3_4 = new Migration(3,4) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE player_accounts ADD COLUMN priceBookVersion INTEGER NOT NULL DEFAULT 0");
        }
    };
    public static final Migration MIGRATION_2_3 = new Migration(2,3) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE player_accounts ADD COLUMN experience INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE saved_builds ADD COLUMN soldOrderId TEXT");
            db.execSQL("CREATE TABLE IF NOT EXISTS customer_orders (ownerId TEXT NOT NULL, orderId TEXT NOT NULL, number INTEGER NOT NULL, requiredRank TEXT NOT NULL, experienceReward INTEGER NOT NULL, budget INTEGER, minimumRamGb INTEGER, minimumStorageGb INTEGER, storageKind TEXT, soldBuildId TEXT, soldBuildRank TEXT, soldBuildNumber INTEGER NOT NULL, marketValue INTEGER NOT NULL, coins INTEGER NOT NULL, experienceBefore INTEGER NOT NULL, completedAt INTEGER NOT NULL, PRIMARY KEY(ownerId,orderId), FOREIGN KEY(ownerId) REFERENCES player_accounts(ownerId) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_customer_orders_ownerId_number ON customer_orders(ownerId,number)");
            db.execSQL("CREATE TABLE IF NOT EXISTS order_required_parts (ownerId TEXT NOT NULL, orderId TEXT NOT NULL, category TEXT NOT NULL, componentId TEXT NOT NULL, PRIMARY KEY(ownerId,orderId,category), FOREIGN KEY(ownerId,orderId) REFERENCES customer_orders(ownerId,orderId) ON UPDATE NO ACTION ON DELETE CASCADE)");
        }
    };
    /** Adds build ownership without deleting accounts, balances or purchase receipts. */
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS saved_builds (ownerId TEXT NOT NULL, buildId TEXT NOT NULL, number INTEGER NOT NULL, createdAt INTEGER NOT NULL, rank TEXT NOT NULL, PRIMARY KEY(ownerId, buildId), FOREIGN KEY(ownerId) REFERENCES player_accounts(ownerId) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_saved_builds_ownerId_number ON saved_builds(ownerId, number)");
            db.execSQL("CREATE TABLE IF NOT EXISTS build_parts (ownerId TEXT NOT NULL, buildId TEXT NOT NULL, category TEXT NOT NULL, offerId TEXT NOT NULL, PRIMARY KEY(ownerId, buildId, category), FOREIGN KEY(ownerId, buildId) REFERENCES saved_builds(ownerId, buildId) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(ownerId, offerId) REFERENCES inventory_entries(ownerId, offerId) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_build_parts_ownerId_offerId ON build_parts(ownerId, offerId)");
        }
    };
}
