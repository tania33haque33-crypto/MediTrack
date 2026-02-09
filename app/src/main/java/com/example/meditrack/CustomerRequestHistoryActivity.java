package com.example.meditrack;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class CustomerRequestHistoryActivity extends AppCompatActivity {

    private RecyclerView rvRequests;
    private RequestAdapter adapter;
    private List<RequestModel> requestList = new ArrayList<>();
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_request_history);

        rvRequests = findViewById(R.id.rvRequestHistory);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(requestList);
        rvRequests.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        CurrentUser.getInstance().initFromPrefs(this);
        userId = CurrentUser.getInstance().getUserId();

        loadRequests();
    }

    private void loadRequests() {
        db.collection("requests")
                .whereEqualTo("requesterId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null) {
                        Toast.makeText(this, "Error: " + err.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    requestList.clear();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            RequestModel req = doc.toObject(RequestModel.class);
                            if (req != null) {
                                requestList.add(req);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
