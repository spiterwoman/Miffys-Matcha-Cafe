package com.example.matchacafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchacafe.data.AppDatabase;
import com.example.matchacafe.data.model.CartItemView;
import com.example.matchacafe.databinding.ActivityOrderSummaryBinding;

import java.util.ArrayList;
import java.util.List;

public class OrderSummaryActivity extends AppCompatActivity {

    private static final double TAX_RATE = 0.065;

    private ActivityOrderSummaryBinding binding;
    private AppDatabase db;
    private OrderSummaryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderSummaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        adapter = new OrderSummaryAdapter(new ArrayList<>());
        binding.rvSummary.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSummary.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnPlaceOrder.setOnClickListener(v -> {
            AppDatabase.dbExecutor().execute(() -> {
                db.cartDao().clear();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Order placed! (placeholder)", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(this, MainActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(i);
                    finish();
                });
            });
        });

        loadSummary();
    }

    private void loadSummary() {
        AppDatabase.dbExecutor().execute(() -> {
            List<CartItemView> items = db.cartDao().getCartItems();
            double subtotal = db.cartDao().getCartSubtotal();
            double tax = subtotal * TAX_RATE;
            double total = subtotal + tax;

            runOnUiThread(() -> {
                adapter.setItems(items);
                binding.tvSubtotal.setText(String.format("Subtotal: $%.2f", subtotal));
                binding.tvTax.setText(String.format("Tax: $%.2f", tax));
                binding.tvTotal.setText(String.format("Total: $%.2f", total));
                binding.btnPlaceOrder.setEnabled(items != null && !items.isEmpty());
            });
        });
    }
}
