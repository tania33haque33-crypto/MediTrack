package com.example.meditrack;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity: product listing (realtime), search, category filter.
 */
public class ProductListActivity extends AppCompatActivity implements ProductAdapter.Listener {

    private RecyclerView recycler;
    private ProductAdapter adapter;
    private FirestoreRepository repo;
    public static final List<CartItem> CART = new ArrayList<>();

    private EditText searchInput;
    private Spinner catSpinner;
    private FloatingActionButton fabCart;

    private List<String> categories = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        recycler = findViewById(R.id.recyclerProducts);
        searchInput = findViewById(R.id.etSearch);
        catSpinner = findViewById(R.id.spinnerCategory);
        fabCart = findViewById(R.id.fabCart);

        adapter = new ProductAdapter(this, this);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        repo = new FirestoreRepository();
        startListening(null);

        fabCart.setOnClickListener(v -> startActivity(new android.content.Intent(this, CartActivity.class)));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                String q = s.toString().trim();
                if (q.isEmpty()) startListening(null);
                else repo.searchByNamePrefix(q, new FirestoreRepository.ProductsListener() {
                    @Override public void onProductsChanged(List<Product> products) { adapter.setItems(products); }
                    @Override public void onError(Exception e) { Toast.makeText(ProductListActivity.this, "Search failed", Toast.LENGTH_SHORT).show(); }
                });
            }
        });

        catSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String cat = (String) parent.getItemAtPosition(position);
                if ("All".equals(cat)) startListening(null);
                else startListening(cat);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void startListening(@Nullable String category) {
        repo.addProductsListener(category, new FirestoreRepository.ProductsListener() {
            @Override public void onProductsChanged(List<Product> products) {
                adapter.setItems(products);
                populateCategories(products);
            }
            @Override public void onError(Exception e) {
                Toast.makeText(ProductListActivity.this, "Failed to load products", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateCategories(List<Product> products) {
        categories.clear();
        categories.add("All");
        for (Product p : products) {
            if (p.getCategory() != null && !categories.contains(p.getCategory())) categories.add(p.getCategory());
        }
        ArrayAdapter<String> arr = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        arr.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        catSpinner.setAdapter(arr);
    }

    @Override
    public void onProductClicked(Product p) {
        android.content.Intent i = new android.content.Intent(this, ProductDetailActivity.class);
        i.putExtra("product", p);
        startActivity(i);
    }

    @Override
    public void onAddToCart(Product p) {
        if (p.getStock() <= 0) {
            Toast.makeText(this, "Out of stock", Toast.LENGTH_SHORT).show();
            return;
        }
        for (CartItem ci : CART) {
            if (ci.getProduct().getId().equals(p.getId())) {
                if (ci.getQuantity() < p.getStock()) {
                    ci.setQuantity(ci.getQuantity() + 1);
                    Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No more stock available", Toast.LENGTH_SHORT).show();
                }
                return;
            }
        }
        CART.add(new CartItem(p, 1));
        Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater mi = getMenuInflater();
        mi.inflate(R.menu.menu_product_list, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull android.view.MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_cart) {
            startActivity(new android.content.Intent(this, CartActivity.class));
            return true;
        } else if (id == R.id.menu_logout) {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            startActivity(new android.content.Intent(this, LoginActivity.class));
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
