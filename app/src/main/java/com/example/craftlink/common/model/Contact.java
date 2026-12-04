package com.example.craftlink.common.model;

import com.google.firebase.firestore.DocumentId;

public class Contact {
    @DocumentId
    public String id;
    public String fName;
    public String lName;
    public String subject;
    public String email;
    public String text;
    public boolean isReplied;
}
