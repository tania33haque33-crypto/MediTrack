package com.example.meditrack;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface CartListener {
        void onQtyChanged(CartItem item, int newQty);
        void onRemove(CartItem item);
    }

    private final Context ctx;
    private final List<CartItem> items = new ArrayList<>();
    private final CartListener listener;

    public CartAdapter(Context ctx, CartListener listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void setItems(List<CartItem> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        CartItem ci = items.get(position);
        holder.name.setText(ci.getProduct().getName());
        holder.qty.setText(String.valueOf(ci.getQuantity()));
        holder.price.setText(String.format("৳ %.2f", ci.getTotal()));
        holder.plus.setOnClickListener(v -> listener.onQtyChanged(ci, ci.getQuantity() + 1));
        holder.minus.setOnClickListener(v -> listener.onQtyChanged(ci, Math.max(1, ci.getQuantity() - 1)));
        holder.remove.setOnClickListener(v -> listener.onRemove(ci));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, qty, price, plus, minus, remove;
        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.cartProductName);
            qty = v.findViewById(R.id.cartQty);
            price = v.findViewById(R.id.cartPrice);
            plus = v.findViewById(R.id.btnPlus);
            minus = v.findViewById(R.id.btnMinus);
            remove = v.findViewById(R.id.btnRemove);
        }
    }
}
