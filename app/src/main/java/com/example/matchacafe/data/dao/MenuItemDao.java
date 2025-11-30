package com.example.matchacafe.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.matchacafe.data.entity.MenuItemEntity;

import java.util.List;

@Dao
public interface MenuItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long upsert(MenuItemEntity item);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<MenuItemEntity> items);

    @Update
    void update(MenuItemEntity item);

    @Query("DELETE FROM menu_items WHERE itemId = :itemId")
    void deleteById(long itemId);

    @Query(
            "SELECT mi.* FROM menu_items mi " +
                    "JOIN categories c ON c.categoryId = mi.categoryId " +
                    "WHERE c.name = :categoryName " +
                    "ORDER BY mi.name COLLATE NOCASE"
    )
    List<MenuItemEntity> getByCategoryName(String categoryName);

    @Query(
            "SELECT * FROM menu_items " +
                    "WHERE isFavorite = 1 " +
                    "ORDER BY name COLLATE NOCASE"
    )
    List<MenuItemEntity> getFavorites();

    @Query("UPDATE menu_items SET isFavorite = :isFavorite WHERE itemId = :itemId")
    void setFavorite(long itemId, boolean isFavorite);

    @Query("SELECT * FROM menu_items WHERE itemId = :itemId LIMIT 1")
    MenuItemEntity getById(long itemId);

    @Query("SELECT c.name FROM categories c JOIN menu_items mi ON mi.categoryId = c.categoryId WHERE mi.itemId = :itemId LIMIT 1")
    String getCategoryNameForItem(long itemId);

    @Query("UPDATE menu_items SET imageName = :imageName WHERE name = :itemName")
    int setImageNameForItemName(String itemName, String imageName);

}
