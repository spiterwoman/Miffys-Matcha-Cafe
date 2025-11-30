package com.example.matchacafe.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.matchacafe.data.entity.CartLineEntity;
import com.example.matchacafe.data.model.CartItemView;

import java.util.List;

@Dao
public interface CartDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(CartLineEntity line);

    @Query("SELECT * FROM cart_lines WHERE itemId = :itemId AND size = :size LIMIT 1")
    CartLineEntity getLine(long itemId, String size);

    @Query("DELETE FROM cart_lines WHERE itemId = :itemId AND size = :size")
    void deleteLine(long itemId, String size);

    @Query("DELETE FROM cart_lines")
    void clear();

    @Query("SELECT IFNULL(SUM(quantity), 0) FROM cart_lines")
    int getTotalQuantity();

    // Size Pricing Rules:
    // S = base - 0.50
    // M = base
    // L = base + 0.75
    @Query(
            "SELECT " +
                    "cl.itemId AS itemId, " +
                    "cl.size AS size, " +
                    "cl.quantity AS quantity, " +
                    "mi.name AS name, " +
                    "mi.imageName AS imageName, " +
                    "c.name AS categoryName, " +
                    "CASE " +
                    "  WHEN cl.size = 'S' THEN (mi.price - 0.50) " +
                    "  WHEN cl.size = 'L' THEN (mi.price + 0.75) " +
                    "  ELSE mi.price " +
                    "END AS unitPrice, " +
                    "(CASE " +
                    "  WHEN cl.size = 'S' THEN (mi.price - 0.50) " +
                    "  WHEN cl.size = 'L' THEN (mi.price + 0.75) " +
                    "  ELSE mi.price " +
                    "END * cl.quantity) AS lineTotal " +
                    "FROM cart_lines cl " +
                    "JOIN menu_items mi ON mi.itemId = cl.itemId " +
                    "JOIN categories c ON c.categoryId = mi.categoryId " +
                    "ORDER BY c.name COLLATE NOCASE, mi.name COLLATE NOCASE"
    )
    List<CartItemView> getCartItems();

    @Query(
            "SELECT IFNULL(SUM(" +
                    "CASE " +
                    "  WHEN cl.size = 'S' THEN (mi.price - 0.50) " +
                    "  WHEN cl.size = 'L' THEN (mi.price + 0.75) " +
                    "  ELSE mi.price " +
                    "END * cl.quantity" +
                    "), 0) " +
                    "FROM cart_lines cl " +
                    "JOIN menu_items mi ON mi.itemId = cl.itemId"
    )
    double getCartSubtotal();
}
