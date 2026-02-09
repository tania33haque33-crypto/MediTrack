package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class SalesFragment extends Fragment {

    private RecyclerView rvSales;
    private FloatingActionButton fabAddSale;
    private FirebaseFirestore db;
    private List<Sale> saleList;
    private SaleAdapter saleAdapter;

    public SalesFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sales, container, false);

        rvSales = view.findViewById(R.id.rvSales);
        fabAddSale = view.findViewById(R.id.fabAddSale);

        db = FirebaseFirestore.getInstance();
        saleList = new ArrayList<>();
        saleAdapter = new SaleAdapter(getContext(), saleList);

        rvSales.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSales.setAdapter(saleAdapter);

        fabAddSale.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), SaleDetailActivity.class))
        );

        loadSalesRealtime();
        return view;
    }

    private void loadSalesRealtime() {
        db.collection("sales")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    saleList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Sale s = doc.toObject(Sale.class);
                            if (s != null) {
                                s.setId(doc.getId());
                                saleList.add(s);
                            }
                        }
                    }
                    saleAdapter.notifyDataSetChanged();
                });
    }
}
