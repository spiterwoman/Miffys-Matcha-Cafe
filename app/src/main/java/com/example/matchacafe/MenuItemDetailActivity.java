package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.appcompat.app.AppCompatActivity;

import com.example.matchacafe.data.AppDatabase;
import com.example.matchacafe.data.entity.CartLineEntity;
import com.example.matchacafe.data.entity.FavoriteEntity;
import com.example.matchacafe.data.entity.MenuItemEntity;
import com.example.matchacafe.databinding.ActivityMenuItemDetailBinding;

public class MenuItemDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "item_id";

    private ActivityMenuItemDetailBinding binding;
    private AppDatabase db;

    private boolean fromFavorites = false;
    private boolean editMode = false;
    private String savedFavoriteSize = "M";
    private boolean supportsSize = true;

    private long itemId = -1;
    private MenuItemEntity item;
    private int qty = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMenuItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        fromFavorites = getIntent().getBooleanExtra("from_favorites", false);
        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1L);

        if (itemId == -1L) {
            Toast.makeText(this, "Missing item_id", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Top bar
        binding.detailBackBtn.setOnClickListener(v -> finish());
        binding.detailCartBtn.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));

        // Quantity
        binding.qtyText.setText(String.valueOf(qty));
        binding.minusBtn.setOnClickListener(v -> {
            if (qty > 1) qty--;
            binding.qtyText.setText(String.valueOf(qty));
        });
        binding.plusBtn.setOnClickListener(v -> {
            if (qty < 99) qty++;
            binding.qtyText.setText(String.valueOf(qty));
        });

        // Edit size buttons (favorites detail editing)
        binding.btnEditSize.setOnClickListener(v -> setEditMode(true));
        binding.btnCancelEdit.setOnClickListener(v -> {
            setSelectedSize(savedFavoriteSize);
            setEditMode(false);
        });

        // Add to cart / Save (when editing favorite size)
        binding.btnAddToCart.setOnClickListener(v -> {
            if (fromFavorites && editMode) {
                final String newSize = supportsSize ? getSelectedSize() : "M";
                savedFavoriteSize = newSize;
                setSelectedSize(savedFavoriteSize);

                AppDatabase.dbExecutor().execute(() -> {
                    int rows = db.favoriteDao().setSize(itemId, newSize);
                    if (rows == 0) db.favoriteDao().upsert(new FavoriteEntity(itemId, newSize));

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Saved size: " + newSize, Toast.LENGTH_SHORT).show();
                        setEditMode(false);
                    });
                });
                return;
            }

            // add-to-cart
            final String size = supportsSize ? getSelectedSize() : "M";
            final int addQty = qty;

            AppDatabase.dbExecutor().execute(() -> {
                CartLineEntity existing = db.cartDao().getLine(itemId, size);
                int newQty = (existing == null ? 0 : existing.quantity) + addQty;
                db.cartDao().upsert(new CartLineEntity(itemId, size, newQty));

                runOnUiThread(() -> {
                    Toast.makeText(this, "Added to cart x" + addQty + " (" + size + ")", Toast.LENGTH_SHORT).show();
                    qty = 1;
                    binding.qtyText.setText(String.valueOf(qty));
                    updateCartBadge();
                });
            });
        });

        loadItem();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    private void updateCartBadge() {
        AppDatabase.dbExecutor().execute(() -> {
            int total = db.cartDao().getTotalQuantity();
            runOnUiThread(() -> {
                if (total <= 0) {
                    binding.tvCartBadge.setVisibility(View.GONE);
                } else {
                    binding.tvCartBadge.setVisibility(View.VISIBLE);
                    binding.tvCartBadge.setText(total > 99 ? "99+" : String.valueOf(total));
                }
            });
        });
    }

    private void loadItem() {
        AppDatabase.dbExecutor().execute(() -> {
            MenuItemEntity loaded = db.menuItemDao().getById(itemId);
            String categoryName = db.menuItemDao().getCategoryNameForItem(itemId);
            boolean sizeSupported = (categoryName == null) || !categoryName.equalsIgnoreCase("Pastries");

            String favSize = "M";
            String dbFavSize = db.favoriteDao().getSize(itemId);
            if (dbFavSize != null && !dbFavSize.trim().isEmpty()) favSize = dbFavSize.trim().toUpperCase();

            final boolean finalSizeSupported = sizeSupported;
            final String finalFavSize = favSize;

            runOnUiThread(() -> {
                if (loaded == null) {
                    Toast.makeText(this, "Item not found: " + itemId, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                item = loaded;
                supportsSize = finalSizeSupported;

                bindItem();

                if (!supportsSize) {
                    binding.sizeLabel.setVisibility(View.GONE);
                    binding.sizeGroup.setVisibility(View.GONE);
                    binding.btnEditSize.setVisibility(View.GONE);
                    binding.btnCancelEdit.setVisibility(View.GONE);
                } else {
                    binding.sizeLabel.setVisibility(View.VISIBLE);
                    binding.sizeGroup.setVisibility(View.VISIBLE);

                    if (fromFavorites) {
                        savedFavoriteSize = finalFavSize;
                        setSelectedSize(savedFavoriteSize);
                        setEditMode(false);
                        binding.btnEditSize.setVisibility(View.VISIBLE);
                    } else {
                        if (binding.sizeGroup.getCheckedRadioButtonId() == -1) binding.rbM.setChecked(true);
                        binding.btnEditSize.setVisibility(View.GONE);
                        binding.btnCancelEdit.setVisibility(View.GONE);
                        setSizeEnabled(true);
                    }
                }

                updateCartBadge();
            });
        });
    }

    private void bindItem() {
        binding.tvName.setText(item.name == null ? "" : item.name);
        binding.tvPrice.setText(String.format("$%.2f", item.price));
        binding.tvDescription.setText(item.description == null ? "" : item.description);

        int resId = getResources().getIdentifier(item.imageName, "drawable", getPackageName());
        if (resId != 0) binding.detailImage.setImageResource(resId);
        else binding.detailImage.setImageResource(R.drawable.placeholder_item);

        updateFavoriteIcon();
        binding.btnFavorite.setOnClickListener(v -> toggleFavorite());
    }

    private void toggleFavorite() {
        final boolean newValue = !item.isFavorite;
        item.isFavorite = newValue;
        updateFavoriteIcon();

        final String sizeForFavorite = supportsSize ? getSelectedSize() : "M";

        AppDatabase.dbExecutor().execute(() -> {
            db.menuItemDao().setFavorite(item.itemId, newValue);

            if (newValue) db.favoriteDao().upsert(new FavoriteEntity(item.itemId, sizeForFavorite));
            else db.favoriteDao().remove(item.itemId);
        });
    }

    private void updateFavoriteIcon() {
        @DrawableRes int icon = item.isFavorite
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off;
        binding.btnFavorite.setImageResource(icon);
    }

    private void setEditMode(boolean enabled) {
        editMode = enabled;
        setSizeEnabled(enabled);
        binding.btnCancelEdit.setVisibility(enabled ? View.VISIBLE : View.GONE);
        binding.btnAddToCart.setText(enabled ? "SAVE" : "ADD TO CART");
    }

    private void setSizeEnabled(boolean enabled) {
        if (!supportsSize) return;
        for (int i = 0; i < binding.sizeGroup.getChildCount(); i++) {
            binding.sizeGroup.getChildAt(i).setEnabled(enabled);
        }
    }

    private void setSelectedSize(String size) {
        if (size == null) size = "M";
        switch (size.trim().toUpperCase()) {
            case "S": binding.rbS.setChecked(true); break;
            case "L": binding.rbL.setChecked(true); break;
            default:  binding.rbM.setChecked(true); break;
        }
    }

    private String getSelectedSize() {
        int id = binding.sizeGroup.getCheckedRadioButtonId();
        if (id == R.id.rbS) return "S";
        if (id == R.id.rbL) return "L";
        return "M";
    }
}
