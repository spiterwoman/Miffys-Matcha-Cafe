package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchacafe.data.AppDatabase;
import com.example.matchacafe.data.entity.CartLineEntity;
import com.example.matchacafe.data.model.CartItemView;
import com.example.matchacafe.databinding.ActivityCartBinding;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.Listener {

    private ActivityCartBinding binding;
    private AppDatabase db;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        adapter = new CartAdapter(new ArrayList<>(), this);
        binding.rvCart.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCart.setAdapter(adapter);

        binding.cartBackBtn.setOnClickListener(v -> finish());

        binding.cartClearBtn.setOnClickListener(v -> {
            AppDatabase.dbExecutor().execute(() -> {
                db.cartDao().clear();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Cart cleared", Toast.LENGTH_SHORT).show();
                    refreshCart();
                });
            });
        });

        binding.btnCheckout.setOnClickListener(v ->
                startActivity(new Intent(this, OrderSummaryActivity.class))
        );

        refreshCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCart();
    }

    private void refreshCart() {
        AppDatabase.dbExecutor().execute(() -> {
            List<CartItemView> items = db.cartDao().getCartItems();
            double subtotal = db.cartDao().getCartSubtotal();

            final List<CartItemView> safeItems = (items == null) ? new ArrayList<>() : items;

            runOnUiThread(() -> {
                adapter.setItems(safeItems);
                binding.tvSubtotal.setText(String.format("Subtotal: $%.2f", subtotal));

                boolean empty = safeItems.isEmpty();
                binding.tvEmpty.setVisibility(empty ? android.view.View.VISIBLE : android.view.View.GONE);
                binding.rvCart.setVisibility(empty ? android.view.View.GONE : android.view.View.VISIBLE);
                binding.btnCheckout.setEnabled(!empty);
            });
        });
    }


    @Override
    public void onMinus(CartItemView line) {
        adjustQty(line, -1);
    }

    @Override
    public void onPlus(CartItemView line) {
        adjustQty(line, +1);
    }

    @Override
    public void onRemove(CartItemView line) {
        AppDatabase.dbExecutor().execute(() -> {
            db.cartDao().deleteLine(line.itemId, line.size);
            runOnUiThread(this::refreshCart);
        });
    }

    private void adjustQty(CartItemView view, int delta) {
        AppDatabase.dbExecutor().execute(() -> {
            CartLineEntity existing = db.cartDao().getLine(view.itemId, view.size);
            int current = (existing == null ? 0 : existing.quantity);
            int newQty = current + delta;

            if (newQty <= 0) {
                db.cartDao().deleteLine(view.itemId, view.size);
            } else {
                db.cartDao().upsert(new CartLineEntity(view.itemId, view.size, newQty));
            }

            runOnUiThread(this::refreshCart);
        });
    }
}
