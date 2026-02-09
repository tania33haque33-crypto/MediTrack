package com.example.meditrack;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartListener {

    private RecyclerView recycler;
    private CartAdapter adapter;
    private TextView tvTotal, btnCheckout;
    private FirebaseFirestore db;

    private List<CartItem> cartItems = new ArrayList<>();
    private String userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recycler = findViewById(R.id.recyclerCart);
        tvTotal = findViewById(R.id.totalAmount);
        btnCheckout = findViewById(R.id.btnCheckout);

        adapter = new CartAdapter(this, this);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        CurrentUser.getInstance().initFromPrefs(this);
        userId = CurrentUser.getInstance().getUserId();
        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        refreshFromFirestore();

        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Place order")
                    .setMessage("Place order for ৳ " + String.format("%.2f", getTotal()))
                    .setPositiveButton("Place", (d, w) -> placeOrder())
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void refreshFromFirestore() {
        db.collection("carts").document(userId)
                .collection("items")
                .get()
                .addOnSuccessListener(query -> {
                    cartItems.clear();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Product p = new Product();
                        p.setId(doc.getId());
                        p.setName(doc.getString("name"));
                        Double priceD = doc.getDouble("price");
                        p.setPrice(priceD != null ? priceD : 0.0);
                        Long stockL = doc.getLong("stock");
                        p.setStock(stockL != null ? stockL : 0L);
                        p.setCategory(doc.getString("category"));
                        p.setImageUrl(doc.getString("imageUrl"));
                        long qty = doc.getLong("quantity") != null ? doc.getLong("quantity") : 1;

                        CartItem ci = new CartItem();
                        ci.setProduct(p);
                        ci.setQuantity((int) qty);
                        cartItems.add(ci);
                    }
                    adapter.setItems(cartItems);
                    tvTotal.setText("Total: ৳ " + String.format("%.2f", getTotal()));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load cart: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private double getTotal() {
        double t = 0;
        for (CartItem ci : cartItems) t += ci.getTotal();
        return t;
    }

    @Override
    public void onQtyChanged(CartItem item, int newQty) {
        Product p = item.getProduct();
        if (newQty > p.getStock()) {
            Toast.makeText(this, "Not enough stock", Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection("carts").document(userId)
                .collection("items").document(p.getId())
                .update("quantity", newQty)
                .addOnSuccessListener(a -> {
                    item.setQuantity(newQty);
                    adapter.notifyDataSetChanged();
                    tvTotal.setText("Total: ৳ " + String.format("%.2f", getTotal()));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to update qty: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onRemove(CartItem item) {
        Product p = item.getProduct();
        db.collection("carts").document(userId)
                .collection("items").document(p.getId())
                .delete()
                .addOnSuccessListener(a -> {
                    Iterator<CartItem> it = cartItems.iterator();
                    while (it.hasNext()) {
                        CartItem c = it.next();
                        if (c.getProduct().getId().equals(item.getProduct().getId())) {
                            it.remove();
                            break;
                        }
                    }
                    adapter.setItems(cartItems);
                    tvTotal.setText("Total: ৳ " + String.format("%.2f", getTotal()));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to remove: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void placeOrder() {
        Map<String, Object> order = new HashMap<>();
        order.put("createdAt", Timestamp.now());
        order.put("total", getTotal());
        order.put("userId", userId);

        List<Map<String,Object>> itemsList = new ArrayList<>();
        for (CartItem ci : cartItems) {
            Map<String,Object> m = new HashMap<>();
            m.put("productId", ci.getProduct().getId());
            m.put("name", ci.getProduct().getName());
            m.put("qty", ci.getQuantity());
            m.put("price", ci.getProduct().getPrice());
            itemsList.add(m);
        }
        order.put("items", itemsList);

        // --- CORRECTED: write directly to Firestore orders collection ---
        db.collection("orders")
                .add(order)
                .addOnSuccessListener(docRef -> {
                    // decrement stock for each product
                    for (CartItem ci : cartItems) {
                        Product p = ci.getProduct();
                        long newStock = p.getStock() - ci.getQuantity();
                        db.collection("medicines").document(p.getId())
                                .update("stock", Math.max(0, newStock));
                    }

                    // clear cart in Firestore
                    clearCartInFirestore();

                    cartItems.clear();
                    adapter.setItems(cartItems);
                    tvTotal.setText("Total: ৳ " + String.format("%.2f", getTotal()));
                    Toast.makeText(CartActivity.this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(CartActivity.this, "Order failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void clearCartInFirestore() {
        db.collection("carts").document(userId)
                .collection("items")
                .get()
                .addOnSuccessListener(q -> {
                    for (DocumentSnapshot d : q.getDocuments()) {
                        d.getReference().delete();
                    }
                });
    }
}
