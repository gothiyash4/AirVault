package com.example.airvault.features.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.airvault.MainActivity;
import com.example.airvault.R;
import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    Button add, products, orders, customers, stock, logout;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            openLogin();
            return;
        }

        initializeViews();

        add.setOnClickListener(v ->
                showMessage("Add Product"));

        products.setOnClickListener(v ->
                showMessage("Manage Products"));

        orders.setOnClickListener(v ->
                showMessage("Manage Orders"));

        customers.setOnClickListener(v ->
                showMessage("Manage Customers"));

        stock.setOnClickListener(v ->
                showMessage("Manage Stock"));

        logout.setOnClickListener(v -> logoutUser());
    }

    private void initializeViews() {

        add = findViewById(R.id.add);
        products = findViewById(R.id.products);
        orders = findViewById(R.id.orders);
        customers = findViewById(R.id.customers);
        stock = findViewById(R.id.stock);
        logout = findViewById(R.id.logout);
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

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}