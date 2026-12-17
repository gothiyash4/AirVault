package com.example.airvault.database;

import com.example.airvault.core.FirebaseConfig;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Source;
import com.google.android.gms.tasks.Task;

import java.util.HashMap;

public class Database {

    FirebaseFirestore db = FirebaseConfig.getDatabase();

    public Task<Void> insertData(String userid) {

        HashMap<String, Object> data = new HashMap<>();

        data.put("name", "AirVault");
        data.put("status", "Connected");

        return db.collection("test")
                .document(userid)
                .set(data);
    }

    public Task<DocumentSnapshot> readData(String userid) {

        return db.collection("test")
                .document(userid)
                .get(Source.SERVER);
    }
}