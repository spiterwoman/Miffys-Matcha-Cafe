package com.example.matchacafe.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorites")
public class FavoriteEntity {

    @PrimaryKey
    public long itemId;

    @NonNull
    @ColumnInfo(defaultValue = "M")
    public String size = "M";

    public FavoriteEntity() {}

    public FavoriteEntity(long itemId, @NonNull String size) {
        this.itemId = itemId;
        this.size = (size == null || size.trim().isEmpty()) ? "M" : size.trim();
    }
}
