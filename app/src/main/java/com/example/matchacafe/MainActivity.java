package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.matchacafe.data.AppDatabase;
import com.example.matchacafe.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements CategoryAdapter.Listener {

    private ActivityMainBinding binding;
    private CategoryAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        styleBadge(binding.tvHomeCartBadge);

        binding.homeCartBtn.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class))
        );
        updateHomeCartBadge();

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

    @Override
    protected void onResume() {
        super.onResume();
        updateHomeCartBadge();
    }

    private void updateHomeCartBadge() {
        AppDatabase.dbExecutor().execute(() -> {
            int total = db.cartDao().getTotalQuantity();

            runOnUiThread(() -> {
                if (total <= 0) {
                    binding.tvHomeCartBadge.setVisibility(android.view.View.GONE);
                } else {
                    binding.tvHomeCartBadge.setVisibility(android.view.View.VISIBLE);
                    binding.tvHomeCartBadge.setText(total > 99 ? "99+" : String.valueOf(total));
                }
            });
        });
    }

    private void styleBadge(TextView tv) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#E53935")); // red
        tv.setBackground(bg);

        tv.setTextColor(Color.WHITE);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setIncludeFontPadding(false);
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
