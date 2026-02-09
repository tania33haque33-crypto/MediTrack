package com.example.meditrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity: product detail and add to cart.
 */
public class ProductDetailActivity extends AppCompatActivity {

    private TextView tvName, tvDesc, tvPrice, tvStock;
    private Button btnAdd;
    private Product product;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        tvName = findViewById(R.id.detailName);
        tvDesc = findViewById(R.id.detailDesc);
        tvPrice = findViewById(R.id.detailPrice);
        tvStock = findViewById(R.id.detailStock);
        btnAdd = findViewById(R.id.detailAddToCart);

        product = (Product) getIntent().getSerializableExtra("product");
        if (product == null) { finish(); return; }

        tvName.setText(product.getName());
        tvDesc.setText(product.getDescription());
        tvPrice.setText(String.format("৳ %.2f", product.getPrice()));
        tvStock.setText(product.getStock() > 0 ? product.getStock() + " available" : "Out of stock");

        btnAdd.setOnClickListener(v -> {
            if (product.getStock() <= 0) {
                Toast.makeText(this, "Out of stock", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean found = false;
            for (CartItem ci : ProductListActivity.CART) {
                if (ci.getProduct().getId().equals(product.getId())) {
                    if (ci.getQuantity() < product.getStock()) ci.setQuantity(ci.getQuantity() + 1);
                    found = true;
                    break;
                }
            }
            if (!found) ProductListActivity.CART.add(new CartItem(product, 1));
            Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
