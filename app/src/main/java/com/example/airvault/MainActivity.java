package com.example.airvault;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.airvault.core.FirebaseConfig;
import com.example.airvault.features.admin.AdminDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    EditText email, password;
    Button login;
    TextView status;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();

        auth = FirebaseConfig.getAuthentication();

        login.setOnClickListener(v -> loginUser());
    }

    private void initializeViews() {

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        login = findViewById(R.id.login);
        status = findViewById(R.id.status);
    }

    private void loginUser() {

        String e = email.getText().toString().trim();
        String p = password.getText().toString();

        if (e.isEmpty() || p.isEmpty()) {
            status.setText("Enter Email and Password");
            return;
        }

        auth.signInWithEmailAndPassword(e, p)

                .addOnSuccessListener(result -> {

                    Intent intent = new Intent(
                            MainActivity.this,
                            AdminDashboardActivity.class);

                    startActivity(intent);
                    finish();
                })

                .addOnFailureListener(error -> {
                    status.setText(error.getMessage());
                });
    }
}