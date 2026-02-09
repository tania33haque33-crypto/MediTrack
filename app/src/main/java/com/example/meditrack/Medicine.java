package com.example.meditrack;

import com.google.firebase.Timestamp;

public class Medicine {
    private String id;
    private String name;
    private int stock;
    private double price;
    private String dosage;
    private String time;
    private int lowStockThreshold;
    private Timestamp expiryDate;

    public Medicine() {}

    public Medicine(String id, String name, int stock, double price, String dosage, String time, int lowStockThreshold, Timestamp expiryDate) {
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.price = price;
        this.dosage = dosage;
        this.time = time;
        this.lowStockThreshold = lowStockThreshold;
        this.expiryDate = expiryDate;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    public Timestamp getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Timestamp expiryDate) { this.expiryDate = expiryDate; }

    public boolean isLowStock() {
        return stock <= lowStockThreshold;
    }
}
