package com.example.meditrack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.ViewHolder> {

    private final List<Medicine> medicineList;
    private final Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener { void onItemClick(Medicine med); }

    public void setOnItemClickListener(OnItemClickListener listener) { this.listener = listener; }

    public MedicineAdapter(Context context, List<Medicine> medicineList) {
        this.context = context;
        this.medicineList = medicineList == null ? new ArrayList<>() : medicineList;
    }

    public void setMedicines(List<Medicine> newList) {
        medicineList.clear();
        if (newList != null) medicineList.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_medicine, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicine med = medicineList.get(position);
        holder.tvName.setText(med.getName() == null ? "Unknown" : med.getName());
        holder.tvStock.setText("Stock: " + med.getStock());
        holder.tvPrice.setText("Price: " + med.getPrice());
        holder.tvDosage.setText("Dosage: " + (med.getDosage() == null ? "-" : med.getDosage()));
        holder.tvTime.setText("Time: " + (med.getTime() == null ? "-" : med.getTime()));

        try {
            if (med.isLowStock()) {
                holder.tvStock.setTextColor(ContextCompat.getColor(context, R.color.red_alert));
            } else {
                holder.tvStock.setTextColor(ContextCompat.getColor(context, R.color.dark_text));
            }
        } catch (Exception ignored){}

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(med);
            } else {
                Intent intent = new Intent(context, MedicineDetailActivity.class);
                intent.putExtra("id", med.getId());
                intent.putExtra("name", med.getName());
                intent.putExtra("stock", med.getStock());
                intent.putExtra("price", med.getPrice());
                intent.putExtra("dosage", med.getDosage());
                intent.putExtra("time", med.getTime());
                intent.putExtra("lowStockThreshold", med.getLowStockThreshold());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() { return medicineList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvStock, tvPrice, tvDosage, tvTime;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMedName);
            tvStock = itemView.findViewById(R.id.tvMedStock);
            tvPrice = itemView.findViewById(R.id.tvMedPrice);
            tvDosage = itemView.findViewById(R.id.tvMedDosage);
            tvTime = itemView.findViewById(R.id.tvMedTime);
        }
    }
}
