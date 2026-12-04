package com.example.craftlink.common.model;

import com.google.firebase.firestore.DocumentId;

import java.util.Date;

public class Notification {
    @DocumentId
    public String id;
    public String title;
    public String text;
    public String type;         // message, offer, service, review
    public boolean isRead;
    public Date date = new Date();
    public String url;
    public String userId;       // AppUser
}
