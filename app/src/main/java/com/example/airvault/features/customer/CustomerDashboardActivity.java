package com.example.airvault.features.customer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.airvault.MainActivity;
import com.example.airvault.R;
import com.example.airvault.core.FirebaseConfig;
import com.example.airvault.database.Database;
import com.example.airvault.features.profile.ProfileActivity;

import com.google.firebase.auth.FirebaseAuth;

public class CustomerDashboardActivity extends AppCompatActivity {

    Button products, orders, profile, logout;
    TextView welcome;

    FirebaseAuth auth;
    Database database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        auth = FirebaseConfig.getAuthentication();
        database = new Database();

        initializeViews();

        products.setEnabled(false);
        orders.setEnabled(false);
        profile.setEnabled(false);

        logout.setOnClickListener(v -> logoutUser());

        checkUserAccess();

        products.setOnClickListener(v -> showMessage("View Products"));

        orders.setOnClickListener(v -> showMessage("My Orders"));

        profile.setOnClickListener(v -> openProfile());
    }

    private void initializeViews() {

        welcome = findViewById(R.id.welcome);
        products = findViewById(R.id.products);
        orders = findViewById(R.id.orders);
        profile = findViewById(R.id.profile);
        logout = findViewById(R.id.logout);
    }

    private void checkUserAccess() {

        if (auth.getCurrentUser() == null) {
            openLogin();
            return;
        }

        String userid = auth.getCurrentUser().getUid();

        database.readUser(userid)

                .addOnSuccessListener(document -> {

                    String role = document.getString("role");
                    String status = document.getString("status");

                    if (!document.exists()
                            || !"customer".equals(role)
                            || !"active".equals(status)) {

                        showMessage("Access Denied");
                        logoutUser();
                        return;
                    }

                    welcome.setText("Welcome "
                            + document.getString("name"));

                    products.setEnabled(true);
                    orders.setEnabled(true);
                    profile.setEnabled(true);
                })

                .addOnFailureListener(error -> {

                    showMessage("Unable to load profile");
                    logoutUser();
                });
    }

    private void openProfile() {

        Intent intent = new Intent(
                this, ProfileActivity.class);

        startActivity(intent);
    }

    private void showMessage(String message) {

        Toast.makeText(this, message,
                Toast.LENGTH_SHORT).show();
    }

    private void logoutUser() {

        auth.signOut();
        openLogin();
    }

    private void openLogin() {

        Intent intent = new Intent(
                this, MainActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}