package com.example.matchacafe;

public class RecentOrder {
    public final int imageRes;
    public final String name;
    public final String desc;
    public final String category;
    public final String when;
    public final double price;

    public RecentOrder(int imageRes, String name, String desc, String category, String when, double price) {
        this.imageRes = imageRes;
        this.name = name;
        this.desc = desc;
        this.category = category;
        this.when = when;
        this.price = price;
    }
}
