package com.example.matchacafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.matchacafe.data.entity.MenuItemEntity;
import com.example.matchacafe.databinding.ItemMenuItemBinding;

import java.util.ArrayList;
import java.util.List;

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.VH> {

    public interface Listener {
        void onItemClick(MenuItemEntity item);
        void onFavoriteClick(MenuItemEntity item);
    }

    private final Listener listener;
    private final List<MenuItemEntity> items = new ArrayList<>();
    private final boolean showFavoriteButton;

    public MenuItemAdapter(List<MenuItemEntity> initial, Listener listener, boolean showFavoriteButton) {
        if (initial != null) items.addAll(initial);
        this.listener = listener;
        this.showFavoriteButton = showFavoriteButton;
    }

    public void setItems(List<MenuItemEntity> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    public int indexOf(long itemId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).itemId == itemId) return i;
        }
        return RecyclerView.NO_POSITION;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMenuItemBinding b = ItemMenuItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        MenuItemEntity item = items.get(position);
        holder.bind(item, listener, showFavoriteButton);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        private final ItemMenuItemBinding b;

        VH(ItemMenuItemBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(MenuItemEntity item, Listener listener, boolean showFavoriteButton) {
            Context ctx = b.getRoot().getContext();

            b.tvName.setText(item.name);
            b.tvDesc.setText(item.description == null ? "" : item.description);
            b.tvPrice.setText(String.format("$%.2f", item.price));

            // Image
            int resId = ctx.getResources().getIdentifier(item.imageName, "drawable", ctx.getPackageName());
            if (resId != 0) b.imgItem.setImageResource(resId);
            else b.imgItem.setImageResource(android.R.drawable.sym_def_app_icon);
            b.getRoot().setOnClickListener(v -> listener.onItemClick(item));

            // Favorite button
            if (showFavoriteButton) {
                b.btnFavorite.setVisibility(View.VISIBLE);
                b.btnFavorite.setImageResource(
                        item.isFavorite ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off
                );
                b.btnFavorite.setOnClickListener(v -> listener.onFavoriteClick(item));
            } else {
                b.btnFavorite.setVisibility(View.GONE);
                b.btnFavorite.setOnClickListener(null);
            }
        }
    }
}
