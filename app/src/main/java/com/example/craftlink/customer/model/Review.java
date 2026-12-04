package com.example.craftlink.customer.model;

import com.google.firebase.firestore.DocumentId;

public class Review {
    @DocumentId
    public String id;
    public String comment;
    public double rate = 0;
    public String customerId;   // AppCustomer
    public String serviceId;    // Service
}
