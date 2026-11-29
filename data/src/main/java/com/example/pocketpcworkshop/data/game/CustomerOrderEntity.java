package com.example.pocketpcworkshop.data.game;

import androidx.annotation.*;
import androidx.room.*;
@Entity(tableName="customer_orders",primaryKeys={"ownerId","orderId"},indices=@Index(value={"ownerId","number"},unique=true),
        foreignKeys=@ForeignKey(entity=PlayerEntity.class,parentColumns="ownerId",childColumns="ownerId",onDelete=ForeignKey.CASCADE))
public class CustomerOrderEntity {
    @NonNull public String ownerId;
    @NonNull public String orderId;
    public long number;
    @NonNull public String requiredRank;
    public long experienceReward;
    @Nullable public Long budget;
    @Nullable public Integer minimumRamGb;
    @Nullable public Integer minimumStorageGb;
    @Nullable public String storageKind;
    @Nullable public String soldBuildId;
    @Nullable public String soldBuildRank;
    public long soldBuildNumber;
    public long marketValue;
    public long coins;
    public long experienceBefore;
    public long completedAt;
    public CustomerOrderEntity(@NonNull String ownerId,@NonNull String orderId,long number,@NonNull String requiredRank,long experienceReward) {
        this.ownerId=ownerId;this.orderId=orderId;this.number=number;this.requiredRank=requiredRank;this.experienceReward=experienceReward;
    }
}
