package com.example.meditrack;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddMedicineActivity extends AppCompatActivity {

    private TextInputEditText etMedName, etDosage, etTime, etStock, etPrice, etLowStockThreshold;
    private MaterialButton btnSaveMedicine;
    private FirebaseFirestore db;
    private String medicineId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_medicine);

        db = FirebaseFirestore.getInstance();

        etMedName = findViewById(R.id.etMedName);
        etDosage = findViewById(R.id.etDosage);
        etTime = findViewById(R.id.etTime);
        etStock = findViewById(R.id.etStock);
        etPrice = findViewById(R.id.etPrice);
        etLowStockThreshold = findViewById(R.id.etLowStockThreshold);
        btnSaveMedicine = findViewById(R.id.btnSaveMedicine);

        if (getIntent().getExtras() != null) {
            medicineId = getIntent().getStringExtra("id");

            String name = getIntent().getStringExtra("name");
            String dosage = getIntent().getStringExtra("dosage");
            String time = getIntent().getStringExtra("time");
            int stock = getIntent().getIntExtra("stock", 0);
            double price = getIntent().getDoubleExtra("price", 0.0);
            int low = getIntent().getIntExtra("lowStockThreshold", 0);

            if (name != null) etMedName.setText(name);
            if (dosage != null) etDosage.setText(dosage);
            if (time != null) etTime.setText(time);
            etStock.setText(String.valueOf(stock));
            etPrice.setText(String.valueOf(price));
            etLowStockThreshold.setText(String.valueOf(low));
        }

        btnSaveMedicine.setOnClickListener(v -> saveMedicine());
    }

    private void saveMedicine() {
        String name = etMedName.getText() == null ? "" : etMedName.getText().toString().trim();
        String dosage = etDosage.getText() == null ? "" : etDosage.getText().toString().trim();
        String time = etTime.getText() == null ? "" : etTime.getText().toString().trim();
        String stockStr = etStock.getText() == null ? "" : etStock.getText().toString().trim();
        String priceStr = etPrice.getText() == null ? "" : etPrice.getText().toString().trim();
        String thresholdStr = etLowStockThreshold.getText() == null ? "" : etLowStockThreshold.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(dosage) || TextUtils.isEmpty(time)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int stock = TextUtils.isEmpty(stockStr) ? 0 : Integer.parseInt(stockStr);
        double price = TextUtils.isEmpty(priceStr) ? 0.0 : Double.parseDouble(priceStr);
        int lowStockThreshold = TextUtils.isEmpty(thresholdStr) ? 10 : Integer.parseInt(thresholdStr);

        Map<String, Object> medicine = new HashMap<>();
        medicine.put("name", name);
        medicine.put("dosage", dosage);
        medicine.put("time", time);
        medicine.put("stock", stock);
        medicine.put("price", price);
        medicine.put("lowStockThreshold", lowStockThreshold);
        medicine.put("expiryDate", Timestamp.now());

        if (medicineId == null) {
            db.collection("medicines")
                    .add(medicine)
                    .addOnSuccessListener(docRef -> {
                        Toast.makeText(this, "✅ Medicine added successfully!", Toast.LENGTH_LONG).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            db.collection("medicines").document(medicineId)
                    .set(medicine)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "✅ Medicine updated successfully!", Toast.LENGTH_LONG).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}
