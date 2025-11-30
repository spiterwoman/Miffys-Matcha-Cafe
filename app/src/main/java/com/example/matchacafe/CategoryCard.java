package com.example.matchacafe;

public class CategoryCard {
    public final String name;
    public final String subtitle;
    public final String imageName;
    public final boolean isGreenCard;

    public CategoryCard(String name, String subtitle, String imageName, boolean isGreenCard) {
        this.name = name;
        this.subtitle = subtitle;
        this.imageName = imageName;
        this.isGreenCard = isGreenCard;
    }
}
