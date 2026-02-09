package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class CustomerDashboardActivity extends AppCompatActivity {

    private Button btnBrowseMedicines, btnViewCart, btnOrderHistory, btnRequestMedicine, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        CurrentUser.getInstance().initFromPrefs(this);

        btnBrowseMedicines = findViewById(R.id.btnBrowseMedicines);
        btnViewCart = findViewById(R.id.btnViewCart);
        btnOrderHistory = findViewById(R.id.btnOrderHistory);
        btnRequestMedicine = findViewById(R.id.btnRequestMedicine);
        btnLogout = findViewById(R.id.btnLogout);

        btnBrowseMedicines.setOnClickListener(v -> {
            Intent i = new Intent(this, CustomerMedicineListActivity.class);
            startActivity(i);
        });
        btnViewCart.setOnClickListener(v -> {
            Intent i = new Intent(this, CartActivity.class);
            startActivity(i);
        });
        btnOrderHistory.setOnClickListener(v -> {
            Intent i = new Intent(this, CustomerOrderHistoryActivity.class);
            startActivity(i);
        });
        btnRequestMedicine.setOnClickListener(v -> {
            Intent i = new Intent(this, RequestMedicineActivity.class);
            startActivity(i);
        });

        btnLogout.setOnClickListener(v -> {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            CurrentUser.getInstance().clear();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
