package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class MedicineListActivity extends AppCompatActivity {

    private RecyclerView rvMedicines;
    private MedicineAdapter medicineAdapter;
    private List<Medicine> medicineList;
    private List<Medicine> filteredList;
    private FirebaseFirestore db;
    private Button btnAddMedicine;
    private EditText etSearchMedicine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_list);

        rvMedicines = findViewById(R.id.rvMedicines);
        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        etSearchMedicine = findViewById(R.id.etSearchMedicine);
        db = FirebaseFirestore.getInstance();

        medicineList = new ArrayList<>();
        filteredList = new ArrayList<>();
        medicineAdapter = new MedicineAdapter(this, filteredList);

        rvMedicines.setLayoutManager(new LinearLayoutManager(this));
        rvMedicines.setAdapter(medicineAdapter);

        btnAddMedicine.setOnClickListener(v -> startActivity(new Intent(MedicineListActivity.this, AddMedicineActivity.class)));

        etSearchMedicine.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { filterMedicines(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        medicineAdapter.setOnItemClickListener(med -> {
            Intent intent = new Intent(MedicineListActivity.this, AddMedicineActivity.class);
            intent.putExtra("id", med.getId());
            intent.putExtra("name", med.getName());
            intent.putExtra("dosage", med.getDosage());
            intent.putExtra("time", med.getTime());
            intent.putExtra("stock", med.getStock());
            intent.putExtra("price", med.getPrice());
            startActivity(intent);
        });

        loadMedicinesRealtime();
    }

    private void loadMedicinesRealtime() {
        db.collection("medicines")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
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
                    filterMedicines(etSearchMedicine.getText().toString());
                });
    }

    private void filterMedicines(String q) {
        filteredList.clear();
        String query = q == null ? "" : q.trim().toLowerCase();
        if (query.isEmpty()) {
            filteredList.addAll(medicineList);
        } else {
            for (Medicine m : medicineList) {
                if (m.getName() != null && m.getName().toLowerCase().contains(query)) {
                    filteredList.add(m);
                }
            }
        }
        medicineAdapter.notifyDataSetChanged();
    }
}
