package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchacafe.data.AppDatabase;
import com.example.matchacafe.data.entity.MenuItemEntity;
import com.example.matchacafe.databinding.ActivityFavoritesBinding;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity implements MenuItemAdapter.Listener {

    private ActivityFavoritesBinding binding;
    private AppDatabase db;

    private final List<MenuItemEntity> allItems = new ArrayList<>();
    private MenuItemAdapter adapter;

    private String lastQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        adapter = new MenuItemAdapter(new ArrayList<>(), this, true);
        binding.rvMenuItems.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMenuItems.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                lastQuery = (s == null) ? "" : s.toString();
                filterAndShow(lastQuery);
            }
        });

        // Bottom nav
        binding.bottomNav.setSelectedItemId(R.id.nav_favorites);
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
                return true;
            }
            if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        AppDatabase.dbExecutor().execute(() -> {
            List<MenuItemEntity> items = db.menuItemDao().getFavorites();
            runOnUiThread(() -> {
                allItems.clear();
                allItems.addAll(items);
                filterAndShow(lastQuery);
            });
        });
    }

    private void filterAndShow(String query) {
        String q = (query == null) ? "" : query.trim().toLowerCase();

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
        i.putExtra("item_id", item.itemId);
        i.putExtra("from_favorites", true);
        startActivity(i);
    }

    @Override
    public void onFavoriteClick(MenuItemEntity item) {
        final boolean newValue = !item.isFavorite;
        item.isFavorite = newValue;

        AppDatabase.dbExecutor().execute(() -> {
            db.menuItemDao().setFavorite(item.itemId, newValue);

            runOnUiThread(() -> {
                if (!newValue) {
                    for (int i = 0; i < allItems.size(); i++) {
                        if (allItems.get(i).itemId == item.itemId) {
                            allItems.remove(i);
                            break;
                        }
                    }
                }
                filterAndShow(lastQuery);
            });
        });
    }
}
