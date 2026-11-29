package com.example.pocketpcworkshop.data.game;

import androidx.room.*;
@Database(entities = {PlayerEntity.class, InventoryEntity.class}, version = 1, exportSchema = true)
public abstract class PlayerDatabase extends RoomDatabase {
    public abstract PlayerDao players();
}
