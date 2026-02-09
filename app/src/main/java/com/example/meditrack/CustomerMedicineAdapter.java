package com.example.meditrack;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CustomerMedicineAdapter extends RecyclerView.Adapter<CustomerMedicineAdapter.ViewHolder> {

    private final Context context;
    private final List<Medicine> medicineList;
    private OnAddToCartListener addToCartListener;
    private OnRequestListener requestListener;

    public interface OnAddToCartListener {
        void onAdd(Medicine medicine);
    }

    public interface OnRequestListener {
        void onRequest(Medicine medicine);
    }

    public void setOnAddToCartListener(OnAddToCartListener listener) {
        this.addToCartListener = listener;
    }

    public void setOnRequestListener(OnRequestListener listener) {
        this.requestListener = listener;
    }

    public CustomerMedicineAdapter(Context context, List<Medicine> list) {
        this.context = context;
        this.medicineList = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_customer_medicine, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Medicine m = medicineList.get(pos);
        h.tvName.setText(m.getName());
        h.tvPrice.setText("৳ " + m.getPrice());
        h.tvStock.setText("Stock: " + m.getStock());

        if (m.getStock() > 0) {
            h.btnAddToCart.setEnabled(true);
            h.btnAddToCart.setOnClickListener(v -> addToCartListener.onAdd(m));
        } else {
            h.btnAddToCart.setEnabled(false);
            h.btnRequest.setVisibility(View.VISIBLE);
            h.btnRequest.setOnClickListener(v -> requestListener.onRequest(m));
        }
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvStock;
        Button btnAddToCart, btnRequest;

        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvMedicineName);
            tvPrice = v.findViewById(R.id.tvMedicinePrice);
            tvStock = v.findViewById(R.id.tvMedicineStock);
            btnAddToCart = v.findViewById(R.id.btnAddToCart);
            btnRequest = v.findViewById(R.id.btnRequest);
        }
    }
}
