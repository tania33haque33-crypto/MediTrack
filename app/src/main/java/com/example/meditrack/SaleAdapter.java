package com.example.meditrack;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {

    private final List<Sale> saleList;
    private final Context context;

    public SaleAdapter(Context context, List<Sale> saleList) {
        this.context = context;
        this.saleList = saleList;
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        Sale s = saleList.get(position);
        holder.tvMedicineName.setText(s.getMedicineName());
        holder.tvQuantity.setText("Qty: " + s.getQuantity());
        holder.tvCustomer.setText("Customer: " + (s.getCustomer() == null ? "N/A" : s.getCustomer()));
        holder.tvDate.setText(s.getFormattedDate());
        holder.itemView.setOnClickListener(v ->
                Toast.makeText(context, "Tap to edit sale (not implemented)", Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return saleList.size();
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedicineName, tvQuantity, tvCustomer, tvDate;
        SaleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedicineName = itemView.findViewById(R.id.tvSaleMedicine);
            tvQuantity = itemView.findViewById(R.id.tvSaleQuantity);
            tvCustomer = itemView.findViewById(R.id.tvSaleCustomer);
            tvDate = itemView.findViewById(R.id.tvSaleDate);
        }
    }
}
