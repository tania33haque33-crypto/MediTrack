package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class InventoryFragment extends Fragment {

    private RecyclerView rvInventory;
    private MedicineAdapter medicineAdapter;
    private List<Medicine> medicineList;
    private FirebaseFirestore db;
    private FloatingActionButton fabAddInventory;

    public InventoryFragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_inventory, container, false);

        rvInventory = view.findViewById(R.id.rvInventory);
        fabAddInventory = view.findViewById(R.id.fabAddInventory);
        db = FirebaseFirestore.getInstance();

        medicineList = new ArrayList<>();
        medicineAdapter = new MedicineAdapter(requireContext(), medicineList);
        rvInventory.setLayoutManager(new LinearLayoutManager(getContext()));
        rvInventory.setAdapter(medicineAdapter);


        medicineAdapter.setOnItemClickListener(med -> {
            Intent intent = new Intent(getActivity(), MedicineDetailActivity.class);
            intent.putExtra("id", med.getId());
            startActivity(intent);
        });


        fabAddInventory.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), MedicineDetailActivity.class))
        );

        loadInventoryRealtime();
        return view;
    }

    private void loadInventoryRealtime() {
        db.collection("medicines")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    medicineList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Medicine med = doc.toObject(Medicine.class);
                            if (med != null) {
                                med.setId(doc.getId());
                                medicineList.add(med);
                            }
                        }
                        // API-23 safe sort by stock ascending
                        Collections.sort(medicineList, new Comparator<Medicine>() {
                            @Override
                            public int compare(Medicine m1, Medicine m2) {
                                return Integer.compare(m1.getStock(), m2.getStock());
                            }
                        });
                    }
                    medicineAdapter.notifyDataSetChanged();
                });
    }
}
