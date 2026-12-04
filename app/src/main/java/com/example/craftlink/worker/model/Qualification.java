package com.example.craftlink.worker.model;

import com.google.firebase.firestore.DocumentId;

public class Qualification {
    @DocumentId
    public String id;
    public String description;
    public String file;         // مش لازم تتعبى
    public String workerId;     // AppWorker
}
