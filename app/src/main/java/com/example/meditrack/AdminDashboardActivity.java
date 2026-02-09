package com.example.meditrack;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = FirebaseFirestore.getInstance();
        bottomNav = findViewById(R.id.bottomNavigation);

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                selected = new DashboardFragment();
            } else if (id == R.id.nav_medicines) {
                selected = new MedicineFragment();
            } else if (id == R.id.nav_sales) {
                selected = new SalesFragment();
            } else if (id == R.id.nav_inventory) {
                selected = new InventoryFragment();
            } else if (id == R.id.nav_more) { // More tab
                selected = new MoreFragment();
            }

            if (selected != null) {
                loadFragment(selected);
                return true;
            }
            return false;
        });



        listenForRequests();
        listenForOrders();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void listenForRequests() {
        db.collection("requests")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    for (DocumentChange dc : value.getDocumentChanges()) {
                        if (dc.getType() == DocumentChange.Type.ADDED) {
                            String medName = dc.getDocument().getString("medicineName");
                            String requester = dc.getDocument().getString("requesterName");
                            Toast.makeText(AdminDashboardActivity.this,
                                    "New medicine request: " + medName + " by " + requester,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void listenForOrders() {
        db.collection("orders")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    for (DocumentChange dc : value.getDocumentChanges()) {
                        if (dc.getType() == DocumentChange.Type.ADDED) {
                            String orderId = dc.getDocument().getId();
                            Toast.makeText(AdminDashboardActivity.this,
                                    "New order received (ID: " + orderId + ")",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}
