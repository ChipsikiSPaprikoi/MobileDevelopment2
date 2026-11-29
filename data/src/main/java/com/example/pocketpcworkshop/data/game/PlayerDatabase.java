package com.example.pocketpcworkshop.data.game;

import androidx.annotation.NonNull;
import androidx.room.*;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {PlayerEntity.class, InventoryEntity.class, SavedBuildEntity.class, BuildPartEntity.class}, version = 2, exportSchema = true)
public abstract class PlayerDatabase extends RoomDatabase {
    public abstract PlayerDao players();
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
