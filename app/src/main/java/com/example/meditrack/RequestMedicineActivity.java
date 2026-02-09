package com.example.meditrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RequestMedicineActivity extends AppCompatActivity {

    private EditText etMedicineName, etDosage, etQuantity, etRequesterName, etContactInfo, etDescription;
    private Button btnSubmit, btnCancel;

    private String userName;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_medicine);

        // Bind views
        etMedicineName = findViewById(R.id.etMedicineName);
        etDosage = findViewById(R.id.etDosage);
        etQuantity = findViewById(R.id.etQuantity);
        etRequesterName = findViewById(R.id.etRequesterName);
        etContactInfo = findViewById(R.id.etContactInfo);
        etDescription = findViewById(R.id.etDescription);

        btnSubmit = findViewById(R.id.btnSubmitRequest);
        btnCancel = findViewById(R.id.btnCancelRequest);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Prefill requester name
        CurrentUser.getInstance().initFromPrefs(this);
        userName = CurrentUser.getInstance().getName();
        etRequesterName.setText(userName);

        // Button listeners
        btnSubmit.setOnClickListener(v -> submitRequest());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitRequest() {
        String medName = etMedicineName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();
        String qtyStr = etQuantity.getText().toString().trim();
        String contact = etContactInfo.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (medName.isEmpty() || dosage.isEmpty() || qtyStr.isEmpty() || contact.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> request = new HashMap<>();
        request.put("medicineName", medName);
        request.put("dosage", dosage);
        request.put("quantity", qty);
        request.put("requesterName", userName);
        request.put("contactInfo", contact);
        request.put("description", desc);
        request.put("timestamp", Timestamp.now());

        db.collection("requests")
                .add(request)
                .addOnSuccessListener(a -> {
                    Toast.makeText(this, "Request sent successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
