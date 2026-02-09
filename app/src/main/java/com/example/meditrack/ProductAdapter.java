package com.example.meditrack;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for product list.
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    public interface Listener {
        void onProductClicked(Product p);
        void onAddToCart(Product p);
    }

    private final Context ctx;
    private final List<Product> list = new ArrayList<>();
    private final Listener listener;

    public ProductAdapter(Context ctx, Listener listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void setItems(List<Product> items) {
        list.clear();
        if (items != null) list.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Product p = list.get(position);
        holder.name.setText(p.getName());
        holder.desc.setText(p.getDescription());
        holder.price.setText(String.format("৳ %.2f", p.getPrice()));
        holder.stock.setText(p.getStock() > 0 ? p.getStock() + " in stock" : "Out of stock");
        holder.itemView.setOnClickListener(v -> listener.onProductClicked(p));
        holder.addBtn.setOnClickListener(v -> listener.onAddToCart(p));
        // TODO: add Glide image loading if you add dependency
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, desc, price, stock, addBtn;
        ImageView thumb;
        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.productName);
            desc = v.findViewById(R.id.productDesc);
            price = v.findViewById(R.id.productPrice);
            stock = v.findViewById(R.id.productStock);
            addBtn = v.findViewById(R.id.btnAddToCart);
            thumb = v.findViewById(R.id.productThumb);
        }
    }
}
