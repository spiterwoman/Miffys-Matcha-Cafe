package com.example.matchacafe.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.matchacafe.data.dao.CartDao;
import com.example.matchacafe.data.dao.CategoryDao;
import com.example.matchacafe.data.dao.FavoriteDao;
import com.example.matchacafe.data.dao.MenuItemDao;
import com.example.matchacafe.data.entity.CartLineEntity;
import com.example.matchacafe.data.entity.CategoryEntity;
import com.example.matchacafe.data.entity.FavoriteEntity;
import com.example.matchacafe.data.entity.MenuItemEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {CategoryEntity.class, MenuItemEntity.class, CartLineEntity.class, FavoriteEntity.class},
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CategoryDao categoryDao();
    public abstract MenuItemDao menuItemDao();
    public abstract CartDao cartDao();
    public abstract FavoriteDao favoriteDao();

    private static volatile AppDatabase INSTANCE;

    private static final ExecutorService DB_EXECUTOR = Executors.newFixedThreadPool(4);
    public static ExecutorService dbExecutor() { return DB_EXECUTOR; }

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) { /* no-op */ }
    };

    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorites` (" +
                            "`itemId` INTEGER NOT NULL, " +
                            "`size` TEXT NOT NULL DEFAULT 'M', " +
                            "PRIMARY KEY(`itemId`)" +
                            ")"
            );

            db.execSQL("UPDATE menu_items SET imageName='matcha' WHERE name='Classic Matcha Latte'");
            db.execSQL("UPDATE menu_items SET imageName='coldmatcha' WHERE name='Strawberry Iced Matcha'");
            db.execSQL("UPDATE menu_items SET imageName='icecream' WHERE name='Matcha Soft Serve'");
            db.execSQL("UPDATE menu_items SET imageName='pastry' WHERE name='Strawberry Matcha Cheesecake'");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "matcha_cafe.db"
                            )
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    DB_EXECUTOR.execute(() ->
                                            INSTANCE.runInTransaction(() -> SeedData.seedIfEmpty(INSTANCE))
                                    );
                                }

                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    DB_EXECUTOR.execute(() ->
                                            INSTANCE.runInTransaction(() -> SeedData.patchImageNames(INSTANCE))
                                    );
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
