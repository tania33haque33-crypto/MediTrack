package com.example.meditrack;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Sale {
    private String id;
    private String medicineId;
    private String medicineName;
    private int quantity;
    private String customer;
    private long timestamp;

    public Sale() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMedicineId() { return medicineId; }
    public void setMedicineId(String medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getCustomer() { return customer; }
    public void setCustomer(String customer) { this.customer = customer; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getFormattedDate() {
        Date d = new Date(timestamp);
        return new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(d);
    }
}
