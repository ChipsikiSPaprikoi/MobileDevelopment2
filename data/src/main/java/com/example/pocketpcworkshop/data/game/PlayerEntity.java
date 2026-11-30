package com.example.pocketpcworkshop.data.game;

import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName = "player_accounts")
public class PlayerEntity {
    @PrimaryKey @NonNull public String ownerId;
    public long balance;
    @ColumnInfo(defaultValue="0") public long experience;
    @ColumnInfo(defaultValue="0") public long priceBookVersion;
    public PlayerEntity(@NonNull String ownerId, long balance) { this.ownerId = ownerId; this.balance = balance; }
}
