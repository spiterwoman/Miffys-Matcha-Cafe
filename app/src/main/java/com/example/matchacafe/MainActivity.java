package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.matchacafe.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements CategoryAdapter.Listener {

    private ActivityMainBinding binding;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new CategoryAdapter(buildCategories(), this);
        binding.rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvCategories.setAdapter(adapter);

        binding.bottomNav.setSelectedItemId(R.id.nav_home);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_profile) { startActivity(new Intent(this, ProfileActivity.class)); return true; }
            if (id == R.id.nav_favorites) { startActivity(new Intent(this, FavoritesActivity.class)); return true; }
            if (id == R.id.nav_settings) { startActivity(new Intent(this, SettingsActivity.class)); return true; }
            return false;
        });
    }

    private List<CategoryCard> buildCategories() {
        List<CategoryCard> list = new ArrayList<>();

        list.add(new CategoryCard(
                "Hot Drinks",
                "Classic matcha latte, vanilla cloud matcha, and more!",
                "matcha",
                true
        ));

        list.add(new CategoryCard(
                "Cold Drinks",
                "Blueberry matcha latte, strawberry matcha latte, and more!",
                "coldmatcha",
                true
        ));

        list.add(new CategoryCard(
                "Pastries",
                "Matcha cookies, tiramisu, cheesecake, and more!",
                "pastry",
                false
        ));

        list.add(new CategoryCard(
                "Ice Cream",
                "Matcha soft serve, swirl cone, affogato, and more!",
                "icecream",
                false
        ));

        return list;
    }


    @Override
    public void onCategoryClick(CategoryCard item) {
        Intent i = new Intent(this, CategoryActivity.class);
        i.putExtra("category_name", item.name);
        startActivity(i);
    }
}
