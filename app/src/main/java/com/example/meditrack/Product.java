package com.example.meditrack;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Product implements Serializable {
    private String id;
    private String name;
    private String description;
    private double price;
    private long stock;
    private String category;
    private String imageUrl;

    public Product() { }

    public Product(String id, String name, String description, double price, long stock, String category, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.imageUrl = imageUrl;
    }

    public Map<String, Object> toMap() {
        Map<String,Object> m = new HashMap<>();
        m.put("name", name);
        m.put("description", description);
        m.put("price", price);
        m.put("stock", stock);
        m.put("category", category);
        m.put("imageUrl", imageUrl);
        return m;
    }

    // getters & setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public long getStock() { return stock; }
    public void setStock(long stock) { this.stock = stock; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
