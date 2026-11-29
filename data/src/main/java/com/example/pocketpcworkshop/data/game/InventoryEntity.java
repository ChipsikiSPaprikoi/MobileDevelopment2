package com.example.pocketpcworkshop.data.game;

import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName = "inventory_entries", primaryKeys = {"ownerId", "offerId"},
        foreignKeys = @ForeignKey(entity = PlayerEntity.class, parentColumns = "ownerId",
                childColumns = "ownerId", onDelete = ForeignKey.CASCADE))
public class InventoryEntity {
    @NonNull public String ownerId;
    @NonNull public String offerId;
    @NonNull public String componentId;
    public long paidPrice;
    public long purchasedAt;
    public InventoryEntity(@NonNull String ownerId, @NonNull String offerId, @NonNull String componentId,
                           long paidPrice, long purchasedAt) {
        this.ownerId = ownerId; this.offerId = offerId; this.componentId = componentId;
        this.paidPrice = paidPrice; this.purchasedAt = purchasedAt;
    }
}
