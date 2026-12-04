package com.example.craftlink.worker.model;

import com.google.firebase.firestore.DocumentId;

import java.util.Date;

public class WorkerOffer {
    @DocumentId
    public String id;
    public String workerId;         // AppWorker
    public String serviceId;        // Service
    public String description;
    public Date offerDate = new Date();
    public boolean workerAccept;
    public boolean customerAccept = true;   // لو الزبون رفض العرض ما نعرضه إله
}
