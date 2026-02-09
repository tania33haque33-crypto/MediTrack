package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class MedicineFragment extends Fragment {

    private RecyclerView rvMedicines;
    private MedicineAdapter medicineAdapter;
    private List<Medicine> medicineList;
    private FirebaseFirestore db;
    private FloatingActionButton fabAddMedicine;

    public MedicineFragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_medicine, container, false);
        rvMedicines = view.findViewById(R.id.rvMedicines);
        fabAddMedicine = view.findViewById(R.id.fabAddMedicine);
        db = FirebaseFirestore.getInstance();

        medicineList = new ArrayList<>();
        medicineAdapter = new MedicineAdapter(requireContext(), medicineList);
        rvMedicines.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMedicines.setAdapter(medicineAdapter);

        // Item click: open AddMedicineActivity in edit mode
        medicineAdapter.setOnItemClickListener(med -> {
            Intent intent = new Intent(getActivity(), AddMedicineActivity.class);
            intent.putExtra("id", med.getId());
            intent.putExtra("name", med.getName());
            intent.putExtra("dosage", med.getDosage());
            intent.putExtra("time", med.getTime());
            intent.putExtra("stock", med.getStock());
            intent.putExtra("price", med.getPrice());
            intent.putExtra("lowStockThreshold", med.getLowStockThreshold());
            startActivity(intent);
        });


        fabAddMedicine.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AddMedicineActivity.class))
        );

        loadMedicinesRealtime();
        return view;
    }

    private void loadMedicinesRealtime() {
        db.collection("medicines")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Error loading medicines", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    medicineList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Medicine med = doc.toObject(Medicine.class);
                            if (med != null) {
                                med.setId(doc.getId());
                                medicineList.add(med);
                            }
                        }
                    }
                    medicineAdapter.notifyDataSetChanged();
                });
    }
}
