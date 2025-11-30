package com.example.matchacafe;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.matchacafe.databinding.ActivityProfileBinding;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private RecentOrdersAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new RecentOrdersAdapter(buildHardcodedOrders());
        binding.rvRecentOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecentOrders.setAdapter(adapter);
    }

    private List<RecentOrder> buildHardcodedOrders() {
        List<RecentOrder> list = new ArrayList<>();

        list.add(new RecentOrder(
                R.drawable.matcha,
                "Classic Matcha Latte",
                "Ceremonial-grade matcha whisked with steamed milk",
                "Hot Drinks",
                "Today",
                5.50
        ));

        list.add(new RecentOrder(
                R.drawable.coldmatcha,
                "Strawberry Iced Matcha",
                "Fresh strawberry puree layered with iced matcha",
                "Cold Drinks",
                "Yesterday",
                6.50
        ));

        list.add(new RecentOrder(
                R.drawable.matchabubbletea,
                "Matcha Bubble Tea",
                "Iced matcha latte with chewy tapioca pearls",
                "Cold Drinks",
                "2 days ago",
                6.75
        ));

        list.add(new RecentOrder(
                R.drawable.cookie,
                "Matcha Cookies",
                "Soft-baked cookies infused with matcha powder",
                "Pastries",
                "3 days ago",
                4.25
        ));

        list.add(new RecentOrder(
                R.drawable.icecream,
                "Matcha Soft Serve",
                "Silky smooth soft-serve with authentic matcha flavor",
                "Ice Cream",
                "1 week ago",
                5.50
        ));

        return list;
    }
}
