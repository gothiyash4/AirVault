package com.example.airvault.database;

import com.example.airvault.core.FirebaseConfig;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.Source;
import com.google.android.gms.tasks.Task;

import java.util.HashMap;

public class Database {

    FirebaseFirestore db = FirebaseConfig.getDatabase();

    public Task<Void> insertUser(String userid,
                                 String name,
                                 String email) {

        HashMap<String, Object> data = new HashMap<>();

        data.put("name", name);
        data.put("email", email);
        data.put("role", "customer");
        data.put("status", "active");
        data.put("registrationDate",
                FieldValue.serverTimestamp());

        return db.collection("users")
                .document(userid)
                .set(data);
    }

    public Task<DocumentSnapshot> readUser(String userid) {

        android.util.Log.d("AirVault", "UID: " + userid);

        android.util.Log.d("AirVault", "Path: users/" + userid);

        android.util.Log.d("AirVault", "Project: "
                + db.getApp().getOptions().getProjectId());

        return db.collection("users")
                .document(userid)
                .get(Source.SERVER);
    }

    public Task<Void> updateName(String userid, String name) {

        return db.collection("users")
                .document(userid)
                .update("name", name);
    }
}