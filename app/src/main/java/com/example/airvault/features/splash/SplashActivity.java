package com.example.airvault.features.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.airvault.MainActivity;
import com.example.airvault.R;
import com.example.airvault.core.FirebaseConfig;
import com.example.airvault.database.Database;
import com.example.airvault.features.admin.AdminDashboardActivity;
import com.example.airvault.features.customer.CustomerDashboardActivity;
import com.example.airvault.features.warehouse.WarehouseDashboardActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    TextView status;

    FirebaseAuth auth;
    Database database;

    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        status = findViewById(R.id.status);

        auth = FirebaseConfig.getAuthentication();
        database = new Database();

        handler.postDelayed(() -> {

            if (!isFinishing() && !isDestroyed()) {

                checkLoginSession();
            }

        }, 2500);
    }

    private void checkLoginSession() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {

            openLogin();
            return;
        }

        status.setText("Checking your account...");

        checkUserRole(user.getUid());
    }

    private void checkUserRole(String userid) {

        database.readUser(userid)

                .addOnSuccessListener(this, document -> {

                    if (!document.exists()) {

                        sessionFailed("User profile not found");
                        return;
                    }

                    String role = document.getString("role");

                    String accountStatus =
                            document.getString("status");

                    if (!"active".equals(accountStatus)) {

                        sessionFailed("Your account is inactive");
                        return;
                    }

                    if ("admin".equals(role)) {

                        openDashboard(AdminDashboardActivity.class);

                    } else if ("customer".equals(role)) {

                        openDashboard(CustomerDashboardActivity.class);

                    } else if ("warehouse".equals(role)) {

                        openDashboard(WarehouseDashboardActivity.class);

                    } else {

                        sessionFailed("Invalid User Role");
                    }
                })

                .addOnFailureListener(this, error -> {

                    sessionFailed("Unable to load profile. Check connection.");
                });
    }

    private void sessionFailed(String message) {

        auth.signOut();

        Toast.makeText(this, message,
                Toast.LENGTH_LONG).show();

        openLogin();
    }

    private void openDashboard(Class<?> dashboard) {

        Intent intent = new Intent(this, dashboard);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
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

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}