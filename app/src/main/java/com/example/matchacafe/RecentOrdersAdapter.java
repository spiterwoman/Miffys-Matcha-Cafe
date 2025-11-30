package com.example.matchacafe;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.matchacafe.databinding.ItemRecentOrderBinding;

import java.util.ArrayList;
import java.util.List;

public class RecentOrdersAdapter extends RecyclerView.Adapter<RecentOrdersAdapter.VH> {

    private final List<RecentOrder> items = new ArrayList<>();

    public RecentOrdersAdapter(List<RecentOrder> initial) {
        if (initial != null) items.addAll(initial);
    }

    public void setItems(List<RecentOrder> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecentOrderBinding b = ItemRecentOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        private final ItemRecentOrderBinding b;

        VH(ItemRecentOrderBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(RecentOrder o) {
            b.img.setImageResource(o.imageRes);
            b.tvName.setText(o.name);
            b.tvDesc.setText(o.desc);

            // Keep category green-ish like your screenshot by coloring just the category word
            // (simple version: color whole meta with a “soft green” if you have one)
            b.tvMeta.setText(o.category + "  •  " + o.when);

            b.tvPrice.setText(String.format("$%.2f", o.price));
        }
    }
}
