package com.example.matchacafe.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

import com.example.matchacafe.data.entity.MenuItemEntity;

public class FavoriteWithItem {
    @Embedded
    public MenuItemEntity item;

    @ColumnInfo(name = "favSize")
    public String favSize;
}
