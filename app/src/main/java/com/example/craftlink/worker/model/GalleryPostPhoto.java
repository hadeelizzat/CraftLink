package com.example.craftlink.worker.model;

import com.google.firebase.firestore.DocumentId;

public class GalleryPostPhoto {
    @DocumentId
    public String id;
    public String galleryPostId;    // GalleryPost
    public String photo;
}
