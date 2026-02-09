package com.example.meditrack;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CustomerOrderHistoryActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private OrderHistoryAdapter adapter;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_order_history);

        recycler = findViewById(R.id.recyclerOrderHistory);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderHistoryAdapter(this, new ArrayList<>());
        recycler.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        CurrentUser.getInstance().initFromPrefs(this);
        userId = CurrentUser.getInstance().getUserId();
        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadOrders();
    }

    private void loadOrders() {
        db.collection("orders")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(query -> {
                    List<Order> orders = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Order o = doc.toObject(Order.class);
                        if (o != null) {
                            o.setId(doc.getId());
                            orders.add(o);
                        }
                    }

                    Collections.sort(orders, (a, b) -> {
                        if (a.getCreatedAt() == null || b.getCreatedAt() == null) return 0;
                        return b.getCreatedAt().toDate().compareTo(a.getCreatedAt().toDate());
                    });
                    adapter.setOrders(orders);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load orders: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
