package com.example.craftlink.common.model;

import com.google.firebase.firestore.DocumentId;

public class City {
    @DocumentId
    public String id;
    public String name;
}
