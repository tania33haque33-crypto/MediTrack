package com.example.meditrack;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class FirestoreRepository {

    private final FirebaseFirestore db;
    private final CollectionReference productsRef;
    private final CollectionReference ordersRef;

    public interface ProductsListener {
        void onProductsChanged(List<Product> products);
        void onError(Exception e);
    }

    public FirestoreRepository() {
        db = FirebaseFirestore.getInstance();
        productsRef = db.collection("medicines");
        ordersRef = db.collection("sales");
    }


    public void addProductsListener(@Nullable final String category,
                                    final ProductsListener listener) {
        Query q = productsRef.orderBy("name", Query.Direction.ASCENDING);
        if (category != null && !category.isEmpty()) {
            q = productsRef.whereEqualTo("category", category)
                    .orderBy("name", Query.Direction.ASCENDING);
        }

        q.addSnapshotListener((snapshots, e) -> {
            if (e != null) {
                listener.onError(e);
                return;
            }

            List<Product> list = new ArrayList<>();
            if (snapshots != null) {
                for (QueryDocumentSnapshot doc : snapshots) {
                    Product p = doc.toObject(Product.class);
                    if (p != null) {
                        p.setId(doc.getId());
                        list.add(p);
                    }
                }
            }
            listener.onProductsChanged(list);
        });
    }


    public void searchByNamePrefix(String prefix, final ProductsListener listener) {
        if (prefix == null || prefix.isEmpty()) {
            addProductsListener(null, listener);
            return;
        }

        String end = prefix + "\uf8ff";
        productsRef.orderBy("name")
                .startAt(prefix)
                .endAt(end)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> out = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Product p = doc.toObject(Product.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            out.add(p);
                        }
                    }
                    listener.onProductsChanged(out);
                })
                .addOnFailureListener(listener::onError);
    }


    public void placeOrder(@NonNull Map<String, Object> orderData,
                           OnSuccessListener<DocumentReference> onSuccess,
                           OnFailureListener onFailure) {
        ordersRef.add(orderData)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void updateProductStock(String productId, long newStock,
                                   OnSuccessListener<Void> onSuccess,
                                   OnFailureListener onFailure) {
        productsRef.document(productId)
                .update("stock", newStock)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }
}
