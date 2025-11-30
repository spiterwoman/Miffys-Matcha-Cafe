package com.example.matchacafe.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

@Entity(
        tableName = "cart_lines",
        primaryKeys = {"itemId", "size"}
)
public class CartLineEntity {

    public long itemId;

    @NonNull
    @ColumnInfo(defaultValue = "M")
    public String size = "M";

    public int quantity;

    public CartLineEntity() {}

    public CartLineEntity(long itemId, @NonNull String size, int quantity) {
        this.itemId = itemId;
        this.size = (size == null || size.trim().isEmpty()) ? "M" : size;
        this.quantity = quantity;
    }
}
