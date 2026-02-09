package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SalesActivity extends AppCompatActivity {

    private RecyclerView rvSales;
    private Button btnAddSale;
    private SearchView svSearchSales;

    private FirebaseFirestore db;
    private List<Sale> saleList, filteredSaleList;
    private SaleAdapter saleAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales);

        rvSales = findViewById(R.id.rvSales);
        btnAddSale = findViewById(R.id.btnAddSale);
        svSearchSales = findViewById(R.id.svSearchSales);
        svSearchSales.setQueryHint("Search by medicine name");

        db = FirebaseFirestore.getInstance();
        saleList = new ArrayList<>();
        filteredSaleList = new ArrayList<>();
        saleAdapter = new SaleAdapter(this, filteredSaleList);

        rvSales.setLayoutManager(new LinearLayoutManager(this));
        rvSales.setAdapter(saleAdapter);

        loadSalesRealtime();

        btnAddSale.setOnClickListener(v -> startActivity(new Intent(SalesActivity.this, SaleDetailActivity.class)));

        svSearchSales.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { filterSales(query); return true; }
            @Override public boolean onQueryTextChange(String newText) { filterSales(newText); return true; }
        });

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(RecyclerView recyclerView,
                                            RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) { return false; }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                Sale sale = filteredSaleList.get(pos);
                // delete sale doc (stock restore optional; see comment below)
                db.collection("sales").document(sale.getId())
                        .delete()
                        .addOnSuccessListener(aVoid -> Toast.makeText(SalesActivity.this, "Sale deleted ✅", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(SalesActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).attachToRecyclerView(rvSales);
    }

    private void loadSalesRealtime() {
        db.collection("sales")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading sales: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    saleList.clear();
                    if (value != null) {
                        for (DocumentChange dc : value.getDocumentChanges()) {
                            Sale s = dc.getDocument().toObject(Sale.class);
                            s.setId(dc.getDocument().getId());
                            switch (dc.getType()) {
                                case ADDED:
                                    saleList.add(0, s);
                                    break;
                                case MODIFIED:
                                    for (int i=0;i<saleList.size();i++){
                                        if (saleList.get(i).getId().equals(s.getId())){
                                            saleList.set(i, s);
                                            break;
                                        }
                                    }
                                    break;
                                case REMOVED:
                                    Iterator<Sale> it = saleList.iterator();
                                    while (it.hasNext()){
                                        if (it.next().getId().equals(s.getId())) {
                                            it.remove();
                                            break;
                                        }
                                    }
                                    break;
                            }
                        }
                    }
                    filterSales(svSearchSales.getQuery().toString());
                });
    }

    private void filterSales(String keyword) {
        filteredSaleList.clear();
        if (keyword == null) keyword = "";
        for (Sale sale : saleList) {
            if (sale.getMedicineName() != null && sale.getMedicineName().toLowerCase().contains(keyword.toLowerCase())) {
                filteredSaleList.add(sale);
            }
        }
        saleAdapter.notifyDataSetChanged();
    }
}
