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

public class RequestFragment extends Fragment {

    private RecyclerView rvRequests;
    private RequestAdapter adapter;
    private List<RequestModel> requestList = new ArrayList<>();
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_requests, container, false);

        rvRequests = view.findViewById(R.id.rvRequests);
        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new RequestAdapter(requestList);
        rvRequests.setAdapter(adapter);

        adapter.setSellListener(request -> {
            Intent intent = new Intent(getActivity(), SaleDetailActivity.class);
            intent.putExtra("medicineName", request.getMedicineName());
            intent.putExtra("quantity", request.getQuantity());
            startActivity(intent);
        });

        db = FirebaseFirestore.getInstance();
        loadRequests();

        return view;
    }

    private void loadRequests() {
        db.collection("requests")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Error loading requests", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    requestList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            RequestModel req = doc.toObject(RequestModel.class);
                            if (req != null) requestList.add(req);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
