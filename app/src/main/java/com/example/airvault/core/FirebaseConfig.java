package com.example.airvault.core;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseConfig {

    public static FirebaseFirestore getDatabase() {
        return FirebaseFirestore.getInstance();
    }

    public static FirebaseAuth getAuthentication() {
        return FirebaseAuth.getInstance();
    }
}