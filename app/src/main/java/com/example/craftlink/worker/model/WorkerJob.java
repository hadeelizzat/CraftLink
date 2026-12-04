package com.example.craftlink.worker.model;

import com.google.firebase.firestore.DocumentId;

public class WorkerJob {
    @DocumentId
    public String id;
    public String workerId;     // AppWorker
    public String categoryId;   // JobCategory
}
