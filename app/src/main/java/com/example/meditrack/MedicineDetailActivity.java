package com.example.meditrack;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class MedicineDetailActivity extends AppCompatActivity {


    private LinearLayout detailContainer;
    private TextView tvName, tvStock, tvPrice, tvDosage, tvTime;
    private Button btnEdit, btnDelete, btnRestock;


    private LinearLayout listContainer;
    private RecyclerView rvMedicines;
    private MedicineAdapter listAdapter;
    private List<Medicine> listMedicines;

    private FirebaseFirestore db;
    private String medicineId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_detail);

        db = FirebaseFirestore.getInstance();
        medicineId = getIntent().getStringExtra("id");


        detailContainer = findViewById(R.id.detailContainer);
        tvName = findViewById(R.id.tvDetailName);
        tvStock = findViewById(R.id.tvDetailStock);
        tvPrice = findViewById(R.id.tvDetailPrice);
        tvDosage = findViewById(R.id.tvDetailDosage);
        tvTime = findViewById(R.id.tvDetailTime);
        btnEdit = findViewById(R.id.btnEditMedicine);
        btnDelete = findViewById(R.id.btnDeleteMedicine);
        btnRestock = findViewById(R.id.btnRestock);


        listContainer = findViewById(R.id.listContainer);
        rvMedicines = findViewById(R.id.rvInventory);

        if (medicineId != null && !medicineId.isEmpty()) {

            detailContainer.setVisibility(View.VISIBLE);
            listContainer.setVisibility(View.GONE);
            showSingleMedicine(medicineId);
        } else {

            detailContainer.setVisibility(View.GONE);
            listContainer.setVisibility(View.VISIBLE);
            setupListMode();
        }
    }

    private void showSingleMedicine(String id) {
        db.collection("medicines").document(id)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc == null || !doc.exists()) {
                        Toast.makeText(this, "Medicine not found", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    Medicine med = doc.toObject(Medicine.class);
                    if (med == null) {
                        Toast.makeText(this, "Medicine data invalid", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    med.setId(doc.getId());

                    // Populate UI
                    tvName.setText(med.getName());
                    tvStock.setText("Stock: " + med.getStock());
                    tvPrice.setText("Price: " + med.getPrice());
                    tvDosage.setText("Dosage: " + med.getDosage());
                    tvTime.setText("Time: " + med.getTime());

                    btnEdit.setOnClickListener(v -> {
                        Intent i = new Intent(MedicineDetailActivity.this, AddMedicineActivity.class);
                        i.putExtra("id", med.getId());
                        i.putExtra("name", med.getName());
                        i.putExtra("stock", med.getStock());
                        i.putExtra("price", med.getPrice());
                        i.putExtra("dosage", med.getDosage());
                        i.putExtra("time", med.getTime());
                        startActivity(i);
                    });

                    btnDelete.setOnClickListener(v -> new AlertDialog.Builder(this)
                            .setTitle("Delete Medicine")
                            .setMessage("Are you sure?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                db.collection("medicines").document(med.getId())
                                        .delete()
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                                            finish();
                                        })
                                        .addOnFailureListener(e -> Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                            })
                            .setNegativeButton("Cancel", null)
                            .show());

                    btnRestock.setOnClickListener(v -> showRestockDialog(med.getId(), med.getStock()));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load medicine: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showRestockDialog(String id, int currentStock) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Enter quantity to add");

        new AlertDialog.Builder(this)
                .setTitle("Restock")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    String s = input.getText().toString().trim();
                    if (s.isEmpty()) return;
                    int add = Integer.parseInt(s);
                    int newStock = currentStock + add;

                    db.collection("medicines").document(id)
                            .update("stock", newStock)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Stock updated", Toast.LENGTH_SHORT).show();
                                showSingleMedicine(id);
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupListMode() {
        listMedicines = new ArrayList<>();
        listAdapter = new MedicineAdapter(this, listMedicines);
        rvMedicines.setLayoutManager(new LinearLayoutManager(this));
        rvMedicines.setAdapter(listAdapter);

        listAdapter.setOnItemClickListener(med -> {
            Intent i = new Intent(MedicineDetailActivity.this, MedicineDetailActivity.class);
            i.putExtra("id", med.getId());
            startActivity(i);
        });

        db.collection("medicines").orderBy("name")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    listMedicines.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Medicine m = doc.toObject(Medicine.class);
                            if (m != null) {
                                m.setId(doc.getId());
                                listMedicines.add(m);
                            }
                        }
                    }
                    listAdapter.notifyDataSetChanged();
                });
    }
}

