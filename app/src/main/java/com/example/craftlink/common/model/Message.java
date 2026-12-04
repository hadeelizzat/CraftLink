package com.example.craftlink.common.model;

import com.google.firebase.firestore.DocumentId;

import java.util.Date;

public class Message {
    @DocumentId
    public String id;
    public String text;
    public Date time = new Date();
    public String senderId;     // AppUser
    public String receiverId;   // AppUser
}
