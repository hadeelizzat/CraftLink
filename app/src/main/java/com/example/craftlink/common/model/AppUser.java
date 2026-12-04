package com.example.craftlink.common.model;

import com.google.firebase.firestore.DocumentId;

import java.util.Date;

public class AppUser {
    @DocumentId
    public String id;                       // = uid
    public String fName;
    public String lName;
    public String photo;                    // عادي تكون فاضية
    public String country;
    public String city;
    public String street;
    public String userType;                 // customer, worker
    public String description;              // السيرة الذاتية
    public String identityNo;               // رقم الهوية
    public Date dateIn = new Date();        // تاريخ الانضمام للمنصة
    public Date lastActiveTime = new Date();// آخر نشاط
    public String whatsApp;
    public String insta;
    public String twitter;
    public String facebook;
    public String website;                  // موقعي الشخصي
    public double lat;
    public double lng;
    public boolean isActive = false;
}
