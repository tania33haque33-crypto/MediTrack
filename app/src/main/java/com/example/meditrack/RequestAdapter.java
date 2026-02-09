package com.example.meditrack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    private List<RequestModel> requestList;

    public interface RequestSellListener {
        void onSellClick(RequestModel request);
    }

    private RequestSellListener sellListener;

    public void setSellListener(RequestSellListener listener) {
        this.sellListener = listener;
    }

    public RequestAdapter(List<RequestModel> requestList) {
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RequestModel req = requestList.get(position);
        holder.tvMedName.setText(req.getMedicineName());
        holder.tvRequester.setText("Requested by: " + req.getRequesterName());
        holder.tvQty.setText("Quantity: " + req.getQuantity());
        holder.tvDesc.setText("Description: " + req.getDescription());


        Object tsObj = req.getTimestamp();
        if (tsObj instanceof Timestamp) {
            Timestamp ts = (Timestamp) tsObj;
            holder.tvTime.setText(new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.getDefault())
                    .format(ts.toDate()));
        } else if (tsObj instanceof java.util.Date) {
            holder.tvTime.setText(new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.getDefault())
                    .format((java.util.Date) tsObj));
        } else if (tsObj instanceof String) {
            holder.tvTime.setText((String) tsObj);
        } else {
            holder.tvTime.setText("N/A");
        }


    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedName, tvRequester, tvQty, tvDesc, tvTime;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedName = itemView.findViewById(R.id.tvMedName);
            tvRequester = itemView.findViewById(R.id.tvRequester);
            tvQty = itemView.findViewById(R.id.tvQty);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvTime = itemView.findViewById(R.id.tvTime);

        }
    }
}
