package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.appcompat.app.AppCompatActivity;

import com.example.matchacafe.data.AppDatabase;
import com.example.matchacafe.data.entity.CartLineEntity;
import com.example.matchacafe.data.entity.MenuItemEntity;
import com.example.matchacafe.databinding.ActivityMenuItemDetailBinding;

public class ItemDetailActivity extends AppCompatActivity {

    private ActivityMenuItemDetailBinding b;
    private AppDatabase db;

    private long itemId = -1;
    private MenuItemEntity item;

    private String selectedSize = "M"; // default size
    private int qty = 1;
    private boolean supportsSizes = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMenuItemDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        db = AppDatabase.getInstance(this);

        itemId = getIntent().getLongExtra("item_id", -1);
        if (itemId == -1) {
            Toast.makeText(this, "Missing item_id", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Back
        b.detailBackBtn.setOnClickListener(v -> finish());

        // Quantity
        renderQty();
        b.minusBtn.setOnClickListener(v -> {
            if (qty > 1) qty--;
            renderQty();
        });
        b.plusBtn.setOnClickListener(v -> {
            qty++;
            renderQty();
        });

        // Size buttons (default M)
        b.rbM.setChecked(true);
        b.sizeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbS) selectedSize = "S";
            else if (checkedId == R.id.rbM) selectedSize = "M";
            else if (checkedId == R.id.rbL) selectedSize = "L";
        });

        // Favorite
        b.btnFavorite.setOnClickListener(v -> toggleFavorite());
        // Add to cart
        b.btnAddToCart.setOnClickListener(v -> addToCart());

        loadItem();
    }

    private void renderQty() {
        b.qtyText.setText(String.valueOf(qty));
    }

    private void loadItem() {
        AppDatabase.dbExecutor().execute(() -> {
            MenuItemEntity loaded = db.menuItemDao().getById(itemId);
            String categoryName = db.menuItemDao().getCategoryNameForItem(itemId);

            boolean isPastry = categoryName != null && categoryName.equalsIgnoreCase("Pastries");

            runOnUiThread(() -> {
                item = loaded;
                supportsSizes = !isPastry;
                b.sizeGroup.setVisibility(supportsSizes ? View.VISIBLE : View.GONE);
                b.sizeLabel.setVisibility(supportsSizes ? View.VISIBLE : View.GONE);

                if (item == null) {
                    Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                b.tvName.setText(item.name == null ? "" : item.name);
                b.tvPrice.setText(String.format("$%.2f", item.price));
                b.tvDescription.setText(item.description == null ? "" : item.description);

                // Image
                int resId = getResources().getIdentifier(item.imageName, "drawable", getPackageName());
                if (resId != 0) b.detailImage.setImageResource(resId);
                else b.detailImage.setImageResource(android.R.drawable.ic_menu_gallery);

                updateFavoriteIcon(item.isFavorite);
            });
        });
    }

    private void toggleFavorite() {
        if (item == null) return;

        final boolean newValue = !item.isFavorite;
        item.isFavorite = newValue;
        updateFavoriteIcon(newValue);

        AppDatabase.dbExecutor().execute(() ->
                db.menuItemDao().setFavorite(item.itemId, newValue)
        );
    }

    private void updateFavoriteIcon(boolean isFav) {
        @DrawableRes int icon = isFav
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off;

        b.btnFavorite.setImageResource(icon);
    }

    private void addToCart() {
        if (item == null) return;

        final long id = item.itemId;
        final String sizeToSave = supportsSizes ? selectedSize : "M"; // pastries have no size

        AppDatabase.dbExecutor().execute(() -> {
            CartLineEntity existing = db.cartDao().getLine(id, sizeToSave);
            int newQty = qty + (existing == null ? 0 : existing.quantity);

            db.cartDao().upsert(new CartLineEntity(id, sizeToSave, newQty));

            runOnUiThread(() ->
                    Toast.makeText(this, "Added to cart (" + sizeToSave + ")", Toast.LENGTH_SHORT).show()
            );
        });
    }
}
