package com.example.matchacafe.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.matchacafe.data.entity.FavoriteEntity;

import java.util.List;

@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(FavoriteEntity fav);

    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    void remove(long itemId);

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemId = :itemId)")
    int isFavorite(long itemId);

    @Query("SELECT itemId FROM favorites ORDER BY itemId DESC")
    List<Long> getAllIds();

    @Query("SELECT size FROM favorites WHERE itemId = :itemId LIMIT 1")
    String getSize(long itemId);

    @Query("UPDATE favorites SET size = :size WHERE itemId = :itemId")
    int setSize(long itemId, String size);
}
