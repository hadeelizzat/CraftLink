package com.example.craftlink.customer.model;

import com.google.firebase.firestore.DocumentId;

public class ServicePhoto {
    @DocumentId
    public String id;
    public String serviceId;    // Service
    public String photo;
}
