package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private TextView tvTotalMedicines, tvLowStockCount;
    private RecyclerView rvLowStock;
    private LowStockAdapter lowStockAdapter;
    private List<Medicine> lowStockList;
    private FirebaseFirestore db;

    public DashboardFragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        tvTotalMedicines = view.findViewById(R.id.tvTotalMedicines);
        tvLowStockCount = view.findViewById(R.id.tvLowStockCount);
        rvLowStock = view.findViewById(R.id.rvLowStock);

        db = FirebaseFirestore.getInstance();

        lowStockList = new ArrayList<>();
        lowStockAdapter = new LowStockAdapter(medicine -> {

            Intent i = new Intent(getActivity(), MedicineDetailActivity.class);
            i.putExtra("id", medicine.getId());
            startActivity(i);
        });

        rvLowStock.setLayoutManager(new LinearLayoutManager(getContext()));
        rvLowStock.setAdapter(lowStockAdapter);

        loadMedicinesRealtime();
        return view;
    }

    private void loadMedicinesRealtime() {
        db.collection("medicines")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    List<Medicine> all = new ArrayList<>();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Medicine m = doc.toObject(Medicine.class);
                            if (m != null) {
                                m.setId(doc.getId());
                                all.add(m);
                            }
                        }
                    }

                    tvTotalMedicines.setText("Total Medicines: " + all.size());

                    lowStockList.clear();
                    for (Medicine m : all) {
                        int threshold = m.getLowStockThreshold() > 0 ? m.getLowStockThreshold() : 10;
                        if (m.getStock() <= threshold) {
                            lowStockList.add(m);
                        }
                    }

                    lowStockAdapter.setMedicines(lowStockList);
                    tvLowStockCount.setText("Low Stock Items: " + lowStockList.size());

                    if (!lowStockList.isEmpty()) {
                        Toast.makeText(getContext(), "⚠ Some medicines are low in stock!", Toast.LENGTH_LONG).show();
                    }
                });
    }
}
