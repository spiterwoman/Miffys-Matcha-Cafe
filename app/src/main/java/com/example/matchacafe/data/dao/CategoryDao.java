package com.example.matchacafe.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.matchacafe.data.entity.CategoryEntity;

import java.util.List;

@Dao
public interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CategoryEntity category);

    @Query("SELECT COUNT(*) FROM categories")
    int count();

    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE")
    List<CategoryEntity> getAll();
}
