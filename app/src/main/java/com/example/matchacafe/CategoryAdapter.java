package com.example.matchacafe;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.matchacafe.databinding.ItemCategoryCardBinding;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface Listener {
        void onCategoryClick(CategoryCard item);
    }

    private final List<CategoryCard> items = new ArrayList<>();
    private final Listener listener;

    public CategoryAdapter(List<CategoryCard> initial, Listener listener) {
        if (initial != null) items.addAll(initial);
        this.listener = listener;
    }

    public void setItems(List<CategoryCard> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryCardBinding b = ItemCategoryCardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        private final ItemCategoryCardBinding b;

        VH(ItemCategoryCardBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(CategoryCard item, Listener listener) {
            Context ctx = b.getRoot().getContext();

            b.tvName.setText(item.name);
            b.tvDesc.setText(item.subtitle);

            int green = Color.parseColor("#A9CBB0");
            int pink  = Color.parseColor("#F6B6C7");
            b.card.setCardBackgroundColor(item.isGreenCard ? green : pink);

            int resId = 0;
            if (item.imageName != null && !item.imageName.trim().isEmpty()) {
                resId = ctx.getResources().getIdentifier(item.imageName, "drawable", ctx.getPackageName());
            }

            if (resId != 0) {
                b.imgCategory.setImageResource(resId);
            } else if ("Hot Drinks".equalsIgnoreCase(item.name)) {
                b.imgCategory.setImageResource(R.drawable.matcha);
            } else {
                b.imgCategory.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            b.card.setOnClickListener(v -> listener.onCategoryClick(item));
        }
    }
}
