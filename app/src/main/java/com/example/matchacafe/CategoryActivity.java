package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchacafe.data.AppDatabase;
import com.example.matchacafe.data.entity.MenuItemEntity;
import com.example.matchacafe.databinding.ActivityCategoryBinding;

import java.util.ArrayList;
import java.util.List;

public class CategoryActivity extends AppCompatActivity implements MenuItemAdapter.Listener {

    private ActivityCategoryBinding binding;
    private AppDatabase db;

    private final List<MenuItemEntity> allItems = new ArrayList<>();
    private MenuItemAdapter adapter;

    private String categoryName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryName = getIntent().getStringExtra("category_name");
        if (categoryName == null) categoryName = "";
        binding.tvCategoryTitle.setText(categoryName);

        db = AppDatabase.getInstance(this);

        adapter = new MenuItemAdapter(new ArrayList<>(), this, false);
        binding.rvMenuItems.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMenuItems.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndShow(s == null ? "" : s.toString());
            }
        });

        // Bottom nav
        binding.bottomNav.setSelectedItemId(R.id.nav_home);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                return true;
            }
            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                return true;
            }
            if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });

        loadCategoryItems();
    }

    private void loadCategoryItems() {
        AppDatabase.dbExecutor().execute(() -> {
            List<MenuItemEntity> items = db.menuItemDao().getByCategoryName(categoryName);
            List<Long> favIds = db.favoriteDao().getAllIds();

            java.util.HashSet<Long> favSet = new java.util.HashSet<>(favIds);
            for (MenuItemEntity mi : items) {
                mi.isFavorite = favSet.contains(mi.itemId);
            }

            runOnUiThread(() -> {
                allItems.clear();
                allItems.addAll(items);
                adapter.setItems(new ArrayList<>(allItems));
            });
        });
    }


    private void filterAndShow(String query) {
        String q = query.trim().toLowerCase();

        List<MenuItemEntity> filtered = new ArrayList<>();
        for (MenuItemEntity item : allItems) {
            String name = item.name == null ? "" : item.name.toLowerCase();
            String desc = item.description == null ? "" : item.description.toLowerCase();
            if (name.contains(q) || desc.contains(q)) filtered.add(item);
        }
        adapter.setItems(filtered);
    }

    @Override
    public void onItemClick(MenuItemEntity item) {
        Intent i = new Intent(this, MenuItemDetailActivity.class);
        i.putExtra(MenuItemDetailActivity.EXTRA_ITEM_ID, item.itemId);
        startActivity(i);
    }


    @Override
    public void onFavoriteClick(MenuItemEntity item) {
        toggleFavorite(item);
    }

    private void toggleFavorite(MenuItemEntity item) {
        final boolean newValue = !item.isFavorite;
        item.isFavorite = newValue;
        adapter.notifyDataSetChanged();

        AppDatabase.dbExecutor().execute(() -> {
            if (newValue) {
                db.favoriteDao().upsert(new com.example.matchacafe.data.entity.FavoriteEntity(item.itemId, "M"));
            } else {
                db.favoriteDao().remove(item.itemId);
            }
        });
    }

}
