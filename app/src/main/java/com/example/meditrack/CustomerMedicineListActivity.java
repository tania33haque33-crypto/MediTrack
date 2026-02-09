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

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerMedicineListActivity extends AppCompatActivity {

    private RecyclerView rvMedicines;
    private CustomerMedicineAdapter adapter;
    private List<Medicine> allMedicines = new ArrayList<>();
    private List<Medicine> filteredList = new ArrayList<>();
    private FirebaseFirestore db;
    private EditText etSearch;
    private Button btnDashboard;

    private String userId, userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_medicine_list);

        rvMedicines = findViewById(R.id.rvMedicines);
        etSearch = findViewById(R.id.etSearchMedicine);
        btnDashboard = findViewById(R.id.btnDashboard);

        db = FirebaseFirestore.getInstance();

        CurrentUser.getInstance().initFromPrefs(this);
        userId = CurrentUser.getInstance().getUserId();
        userName = CurrentUser.getInstance().getName();

        if (userId == null) {
            Toast.makeText(this, "User not logged in. Please login again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        adapter = new CustomerMedicineAdapter(this, filteredList);
        rvMedicines.setLayoutManager(new LinearLayoutManager(this));
        rvMedicines.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { filterMedicines(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        adapter.setOnAddToCartListener(this::addToCart);
        adapter.setOnRequestListener(this::openRequestForm);

        btnDashboard.setOnClickListener(v -> {
            startActivity(new Intent(CustomerMedicineListActivity.this, CustomerDashboardActivity.class));
            finish();
        });

        loadMedicines();
    }

    private void loadMedicines() {
        db.collection("medicines")
                .orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    allMedicines.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Medicine med = doc.toObject(Medicine.class);
                            if (med != null) {
                                med.setId(doc.getId());
                                allMedicines.add(med);
                            }
                        }
                    }
                    filterMedicines(etSearch.getText().toString());
                });
    }

    private void filterMedicines(String query) {
        filteredList.clear();
        String q = query.toLowerCase().trim();
        for (Medicine m : allMedicines) {
            if (m.getName() != null && m.getName().toLowerCase().contains(q)) {
                filteredList.add(m);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void addToCart(Medicine med) {
        if (userId == null || userId.trim().isEmpty()) {
            Toast.makeText(this, "User not logged in. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("carts").document(userId)
                .collection("items").document(med.getId())
                .set(med)
                .addOnSuccessListener(a -> Toast.makeText(this, med.getName() + " added to cart", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void openRequestForm(Medicine med) {
        Intent intent = new Intent(this, RequestMedicineActivity.class);
        intent.putExtra("medicineId", med.getId());
        intent.putExtra("medicineName", med.getName());
        startActivity(intent);
    }
}
