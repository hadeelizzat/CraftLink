package com.example.craftlink.customer.model;

import com.example.craftlink.common.model.ServiceState;
import com.google.firebase.firestore.DocumentId;

import java.util.Date;

public class Service {
    @DocumentId
    public String id;
    public String title;
    public String description;
    public double lat;
    public double lng;
    public double priceFrom;
    public double priceTo;
    public String location;
    public Date publishDate = new Date();
    public boolean urgent;              // هل هي مستعجلة
    public String customerId;           // AppCustomer
    public String workerId;             // AppWorker (يتعبّى لما ينقبل عرض)
    public String categoryId;           // JobCategory
    public ServiceState state = ServiceState.Open;
}
