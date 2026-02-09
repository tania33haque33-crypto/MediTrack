package com.example.meditrack;

import com.google.firebase.Timestamp;

public class RequestModel {
    private String medicineName;
    private String requesterName;
    private String description;
    private int quantity;
    private Timestamp timestamp;  // ✅ Use Firebase Timestamp


    public RequestModel() {}

    public RequestModel(String medicineName, String requesterName, String description, int quantity, Timestamp timestamp) {
        this.medicineName = medicineName;
        this.requesterName = requesterName;
        this.description = description;
        this.quantity = quantity;
        this.timestamp = timestamp;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}
