package com.example.matchacafe.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "menu_items",
        foreignKeys = @ForeignKey(
                entity = CategoryEntity.class,
                parentColumns = "categoryId",
                childColumns = "categoryId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = {"categoryId", "name"})
        }
)
public class MenuItemEntity {

    @PrimaryKey(autoGenerate = true)
    public long itemId;

    public long categoryId;

    @NonNull
    public String name = "";

    public String description;

    public double price;

    public String imageName;

    public boolean isFavorite;

    public boolean isCustom;

    public String notes;
}
