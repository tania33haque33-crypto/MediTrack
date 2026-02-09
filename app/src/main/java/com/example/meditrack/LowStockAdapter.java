package com.example.meditrack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class LowStockAdapter extends RecyclerView.Adapter<LowStockAdapter.ViewHolder> {

    private final List<Medicine> medicineList = new ArrayList<>();
    private final OnLowStockClick listener;

    public LowStockAdapter(OnLowStockClick listener) {
        this.listener = listener;
    }

    public void setMedicines(List<Medicine> medicines) {
        medicineList.clear();
        if (medicines != null) medicineList.addAll(medicines);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LowStockAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_low_stock, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull LowStockAdapter.ViewHolder holder, int position) {
        Medicine med = medicineList.get(position);
        holder.tvMedicineName.setText(med.getName() == null ? "Unknown" : med.getName());
        holder.tvStock.setText("Stock: " + med.getStock());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(med);
        });
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMedicineName;
        final TextView tvStock;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedicineName = itemView.findViewById(R.id.tvMedicineName);
            tvStock = itemView.findViewById(R.id.tvStock);
        }
    }

    public interface OnLowStockClick {
        void onItemClick(Medicine medicine);
    }
}
