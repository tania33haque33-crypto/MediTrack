package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment {

    private RecyclerView rvOrders;
    private OrderHistoryAdapter adapter;
    private List<Order> orderList;
    private FirebaseFirestore db;

    public OrdersFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        rvOrders = view.findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));

        orderList = new ArrayList<>();
        adapter = new OrderHistoryAdapter(requireContext(), orderList);
        rvOrders.setAdapter(adapter);

        // Handle Sell button click
        adapter.setSellListener(order -> {
            Intent intent = new Intent(getActivity(), SaleDetailActivity.class);
            intent.putExtra("orderId", order.getId());
            startActivity(intent);
        });

        db = FirebaseFirestore.getInstance();
        loadOrdersRealtime();

        return view;
    }

    private void loadOrdersRealtime() {
        db.collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(),
                                "Error loading orders: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    orderList.clear();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Order o = doc.toObject(Order.class);
                            if (o != null) {
                                o.setId(doc.getId());
                                orderList.add(o);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
