package com.example.meditrack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.VH> {

    private final Context ctx;
    private final List<Order> orders;


    public interface OnSellClickListener {
        void onSellClick(Order order);
    }

    private OnSellClickListener sellListener;

    public void setSellListener(OnSellClickListener listener) {
        this.sellListener = listener;
    }

    public OrderHistoryAdapter(Context ctx, List<Order> orders) {
        this.ctx = ctx;
        this.orders = orders;
    }

    public void setOrders(List<Order> list) {
        orders.clear();
        if (list != null) orders.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Order o = orders.get(position);

        holder.tvOrderId.setText("Order ID: " + o.getId());
        holder.tvUserId.setText("User ID: " + o.getUserId());
        holder.tvTotal.setText("Total: ৳ " + String.format("%.2f", o.getTotal()));

        // Display items
        StringBuilder itemsStr = new StringBuilder();
        if (o.getItems() != null) {
            for (Map<String, Object> m : o.getItems()) {
                itemsStr.append(m.get("name"))
                        .append(" x")
                        .append(m.get("qty"))
                        .append("\n");
            }
        }
        holder.tvItems.setText(itemsStr.toString());

        // Sell button click
        holder.btnSellOrder.setOnClickListener(v -> {
            if (sellListener != null) {
                sellListener.onSellClick(o);
            } else {
                // fallback default
                Intent intent = new Intent(ctx, SaleDetailActivity.class);
                intent.putExtra("orderId", o.getId());
                ctx.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvUserId, tvTotal, tvItems;
        Button btnSellOrder;

        VH(@NonNull View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvUserId = v.findViewById(R.id.tvUserId);
            tvTotal = v.findViewById(R.id.tvTotal);
            tvItems = v.findViewById(R.id.tvItems);
            btnSellOrder = v.findViewById(R.id.btnSellOrder);
        }
    }
}
