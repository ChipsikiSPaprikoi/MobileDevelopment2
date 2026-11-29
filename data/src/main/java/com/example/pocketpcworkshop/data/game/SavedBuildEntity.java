package com.example.pocketpcworkshop.data.game;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.*;
@Entity(tableName = "saved_builds", primaryKeys = {"ownerId", "buildId"},
        indices = @Index(value = {"ownerId", "number"}, unique = true),
        foreignKeys = @ForeignKey(entity = PlayerEntity.class, parentColumns = "ownerId", childColumns = "ownerId", onDelete = ForeignKey.CASCADE))
public class SavedBuildEntity {
    @NonNull public String ownerId;
    @NonNull public String buildId;
    public long number;
    public long createdAt;
    @NonNull public String rank;
    @Nullable public String soldOrderId;
    public SavedBuildEntity(@NonNull String ownerId, @NonNull String buildId, long number, long createdAt, @NonNull String rank) {
        this.ownerId = ownerId; this.buildId = buildId; this.number = number; this.createdAt = createdAt; this.rank = rank;
    }
}
