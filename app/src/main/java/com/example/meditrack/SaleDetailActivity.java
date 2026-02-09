package com.example.meditrack;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaleDetailActivity extends AppCompatActivity {

    private Spinner spMedicine;
    private EditText etQuantity, etCustomer;
    private Button btnSaveSale;
    private TextView tvTotal;

    private FirebaseFirestore db;
    private List<Medicine> medicineList;
    private List<String> medicineNames;
    private List<String> medicineIds;

    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sale_detail);

        spMedicine = findViewById(R.id.spMedicine);
        etQuantity = findViewById(R.id.etQuantity);
        etCustomer = findViewById(R.id.etCustomer);
        btnSaveSale = findViewById(R.id.btnSaveSale);
        tvTotal = findViewById(R.id.tvSaleTotal);

        db = FirebaseFirestore.getInstance();
        medicineList = new ArrayList<>();
        medicineNames = new ArrayList<>();
        medicineIds = new ArrayList<>();

        orderId = getIntent().getStringExtra("orderId");

        loadMedicines();

        btnSaveSale.setOnClickListener(v -> saveSale());

        spMedicine.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) { computeTotal(); }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { computeTotal(); }
        });

        // Prefill fields if orderId is passed
        if (!TextUtils.isEmpty(orderId)) prefillFromOrder();
    }

    private void loadMedicines() {
        db.collection("medicines")
                .orderBy("name")
                .get()
                .addOnSuccessListener(query -> {
                    medicineList.clear();
                    medicineNames.clear();
                    medicineIds.clear();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Medicine med = doc.toObject(Medicine.class);
                        if (med != null) {
                            med.setId(doc.getId());
                            medicineList.add(med);
                            medicineNames.add(med.getName());
                            medicineIds.add(doc.getId());
                        }
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                            android.R.layout.simple_spinner_item, medicineNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spMedicine.setAdapter(adapter);
                    computeTotal();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load medicines: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void prefillFromOrder() {
        db.collection("orders").document(orderId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Order order = doc.toObject(Order.class);
                        if (order != null && order.getItems() != null && !order.getItems().isEmpty()) {
                            Map<String,Object> firstItem = order.getItems().get(0);
                            String medName = (String) firstItem.get("name");
                            Long qty = (Long) firstItem.get("qty");
                            String customerId = order.getUserId();

                            int pos = medicineNames.indexOf(medName);
                            if (pos >= 0) spMedicine.setSelection(pos);
                            etQuantity.setText(String.valueOf(qty != null ? qty : 1));
                            etCustomer.setText(customerId);
                        }
                    }
                });
    }

    private void computeTotal() {
        int pos = spMedicine.getSelectedItemPosition();
        int qty = 0;
        try {
            String qs = etQuantity.getText().toString().trim();
            if (!qs.isEmpty()) qty = Integer.parseInt(qs);
        } catch (Exception ignored) {}

        double unitPrice = 0.0;
        if (pos >= 0 && pos < medicineList.size()) {
            unitPrice = medicineList.get(pos).getPrice();
        }
        double total = unitPrice * qty;
        if (tvTotal != null) tvTotal.setText("Total: " + String.format("%.2f", total) + " Tk");
    }

    private void saveSale() {
        String qtyStr = etQuantity.getText().toString().trim();
        String customer = etCustomer.getText().toString().trim();
        int position = spMedicine.getSelectedItemPosition();

        if (TextUtils.isEmpty(qtyStr) || position < 0) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedMedId = medicineIds.get(position);
        String selectedMedName = medicineNames.get(position);
        double unitPrice = medicineList.get(position).getPrice();
        double totalAmount = unitPrice * quantity;

        db.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentSnapshot snap = transaction.get(db.collection("medicines").document(selectedMedId));
            Long currentStockLong = snap.getLong("stock");
            long currentStock = (currentStockLong == null) ? 0L : currentStockLong;

            if (currentStock < quantity) throw new RuntimeException("Not enough stock");

            transaction.update(db.collection("medicines").document(selectedMedId), "stock", currentStock - quantity);

            Map<String, Object> sale = new HashMap<>();
            sale.put("medicineId", selectedMedId);
            sale.put("medicineName", selectedMedName);
            sale.put("quantity", quantity);
            sale.put("customer", TextUtils.isEmpty(customer) ? "Guest" : customer);
            sale.put("timestamp", System.currentTimeMillis());
            sale.put("totalAmount", totalAmount);

            transaction.set(db.collection("sales").document(), sale);
            return null;
        }).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Sale recorded successfully! Total: " + String.format("%.2f", totalAmount) + " Tk", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
