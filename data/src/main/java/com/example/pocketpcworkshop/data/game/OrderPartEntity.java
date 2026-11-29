package com.example.pocketpcworkshop.data.game;

import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName="order_required_parts",primaryKeys={"ownerId","orderId","category"},
        foreignKeys=@ForeignKey(entity=CustomerOrderEntity.class,parentColumns={"ownerId","orderId"},childColumns={"ownerId","orderId"},onDelete=ForeignKey.CASCADE))
public class OrderPartEntity {
    @NonNull public String ownerId;
    @NonNull public String orderId;
    @NonNull public String category;
    @NonNull public String componentId;
    public OrderPartEntity(@NonNull String ownerId,@NonNull String orderId,@NonNull String category,@NonNull String componentId) {
        this.ownerId=ownerId;this.orderId=orderId;this.category=category;this.componentId=componentId;
    }
}
