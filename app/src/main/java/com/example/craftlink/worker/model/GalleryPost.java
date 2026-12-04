package com.example.craftlink.worker.model;

import com.google.firebase.firestore.DocumentId;

public class GalleryPost {
    @DocumentId
    public String id;
    public String title;
    public String description;
    public String workerId;     // AppWorker
}
