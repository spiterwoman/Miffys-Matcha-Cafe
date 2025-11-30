package com.example.matchacafe.data.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;

public class CartItemView {

    @ColumnInfo(name = "itemId")
    public long itemId;

    @NonNull
    @ColumnInfo(name = "size")
    public String size;

    @ColumnInfo(name = "quantity")
    public int quantity;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "unitPrice")
    public double unitPrice;

    @ColumnInfo(name = "lineTotal")
    public double lineTotal;

    @ColumnInfo(name = "imageName")
    public String imageName;

    @ColumnInfo(name = "categoryName")
    public String categoryName;
}
