package com.example.airvault.features.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.airvault.MainActivity;
import com.example.airvault.R;
import com.example.airvault.core.FirebaseConfig;
import com.example.airvault.database.Database;
import com.example.airvault.features.profile.ProfileActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    Button add, products, orders, customers, stock, profile, logout;

    FirebaseAuth auth;
    Database database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        auth = FirebaseConfig.getAuthentication();
        database = new Database();

        initializeViews();

        enableButtons(false);

        logout.setOnClickListener(v -> logoutUser());

        checkUserAccess();

        add.setOnClickListener(v -> showMessage("Add Product"));

        products.setOnClickListener(v -> showMessage("Manage Products"));

        orders.setOnClickListener(v -> showMessage("Manage Orders"));

        customers.setOnClickListener(v -> showMessage("Manage Customers"));

        stock.setOnClickListener(v -> showMessage("Manage Stock"));

        profile.setOnClickListener(v -> openProfile());
    }

    private void initializeViews() {

        add = findViewById(R.id.add);
        products = findViewById(R.id.products);
        orders = findViewById(R.id.orders);
        customers = findViewById(R.id.customers);
        stock = findViewById(R.id.stock);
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
                            || !"admin".equals(role)
                            || !"active".equals(status)) {

                        showMessage("Access Denied");
                        logoutUser();
                        return;
                    }

                    enableButtons(true);
                })

                .addOnFailureListener(error -> {

                    showMessage("Unable to load profile");
                    logoutUser();
                });
    }

    private void enableButtons(boolean enabled) {

        add.setEnabled(enabled);
        products.setEnabled(enabled);
        orders.setEnabled(enabled);
        customers.setEnabled(enabled);
        stock.setEnabled(enabled);
        profile.setEnabled(enabled);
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