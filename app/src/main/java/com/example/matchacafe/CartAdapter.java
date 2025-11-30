package com.example.matchacafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.matchacafe.data.model.CartItemView;
import com.example.matchacafe.databinding.ItemCartLineBinding;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface Listener {
        void onMinus(CartItemView line);
        void onPlus(CartItemView line);
        void onRemove(CartItemView line);
    }

    private final List<CartItemView> items = new ArrayList<>();
    private final Listener listener;

    public CartAdapter(List<CartItemView> initial, Listener listener) {
        if (initial != null) items.addAll(initial);
        this.listener = listener;
    }

    public void setItems(List<CartItemView> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartLineBinding b = ItemCartLineBinding.inflate(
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
        private final ItemCartLineBinding b;

        VH(ItemCartLineBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(CartItemView line, Listener listener) {
            Context ctx = b.getRoot().getContext();

            b.tvName.setText(line.name);
            b.tvMeta.setText("Size: " + line.size + " • " + line.categoryName);
            b.tvUnitPrice.setText(String.format("$%.2f each", line.unitPrice));
            b.tvLineTotal.setText(String.format("$%.2f", line.lineTotal));
            b.tvQty.setText(String.valueOf(line.quantity));

            int resId = ctx.getResources().getIdentifier(line.imageName, "drawable", ctx.getPackageName());
            if (resId != 0) b.imgItem.setImageResource(resId);
            else b.imgItem.setImageResource(android.R.drawable.sym_def_app_icon);

            b.btnMinus.setOnClickListener(v -> listener.onMinus(line));
            b.btnPlus.setOnClickListener(v -> listener.onPlus(line));
            b.btnRemove.setOnClickListener(v -> listener.onRemove(line));
        }
    }
}
