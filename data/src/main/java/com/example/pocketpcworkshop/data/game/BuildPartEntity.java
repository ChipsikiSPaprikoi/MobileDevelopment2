package com.example.pocketpcworkshop.data.game;

import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName = "build_parts", primaryKeys = {"ownerId", "buildId", "category"},
        indices = @Index(value = {"ownerId", "offerId"}, unique = true),
        foreignKeys = {
                @ForeignKey(entity = SavedBuildEntity.class, parentColumns = {"ownerId", "buildId"}, childColumns = {"ownerId", "buildId"}, onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = InventoryEntity.class, parentColumns = {"ownerId", "offerId"}, childColumns = {"ownerId", "offerId"}, onDelete = ForeignKey.CASCADE)
        })
public class BuildPartEntity {
    @NonNull public String ownerId;
    @NonNull public String buildId;
    @NonNull public String category;
    @NonNull public String offerId;
    public BuildPartEntity(@NonNull String ownerId, @NonNull String buildId, @NonNull String category, @NonNull String offerId) {
        this.ownerId = ownerId; this.buildId = buildId; this.category = category; this.offerId = offerId;
    }
}
