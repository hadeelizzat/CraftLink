package com.example.craftlink.common.model;

import com.google.firebase.firestore.DocumentId;

public class JobCategory {
    @DocumentId
    public String id;
    public String name;     // كهرباء، سباكة، تصميم، برمجة...

}
