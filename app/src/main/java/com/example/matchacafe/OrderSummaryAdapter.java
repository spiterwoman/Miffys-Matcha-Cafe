package com.example.matchacafe;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.matchacafe.data.model.CartItemView;
import com.example.matchacafe.databinding.ItemOrderSummaryLineBinding;

import java.util.ArrayList;
import java.util.List;

public class OrderSummaryAdapter extends RecyclerView.Adapter<OrderSummaryAdapter.VH> {

    private final List<CartItemView> items = new ArrayList<>();

    public OrderSummaryAdapter(List<CartItemView> initial) {
        if (initial != null) items.addAll(initial);
    }

    public void setItems(List<CartItemView> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderSummaryLineBinding b = ItemOrderSummaryLineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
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
        private final ItemOrderSummaryLineBinding b;

        VH(ItemOrderSummaryLineBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(CartItemView line) {
            b.tvName.setText(line.name);
            b.tvMeta.setText("Size: " + line.size + " • Qty: " + line.quantity);
            b.tvTotal.setText(String.format("$%.2f", line.lineTotal));
        }
    }
}
