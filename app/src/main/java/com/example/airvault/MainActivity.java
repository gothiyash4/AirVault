package com.example.airvault;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.airvault.core.FirebaseConfig;
import com.example.airvault.database.Database;
import com.example.airvault.features.admin.AdminDashboardActivity;
import com.example.airvault.features.auth.RegisterActivity;
import com.example.airvault.features.auth.ForgotPasswordActivity;
import com.example.airvault.features.customer.CustomerDashboardActivity;
import com.example.airvault.features.warehouse.WarehouseDashboardActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    EditText email, password;
    Button login;
    TextView status, register, forgot;

    FirebaseAuth auth;
    Database database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();

        auth = FirebaseConfig.getAuthentication();
        database = new Database();

        login.setOnClickListener(v -> loginUser());

        register.setOnClickListener(v -> openRegister());

        forgot.setOnClickListener(v -> openForgotPassword());
    }

    private void initializeViews() {

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        login = findViewById(R.id.login);
        status = findViewById(R.id.status);
        register = findViewById(R.id.register);
        forgot = findViewById(R.id.forgot);
    }

    private void loginUser() {

        String e = email.getText().toString().trim();
        String p = password.getText().toString();

        status.setText("");

        if (e.isEmpty()) {
            status.setText("Please enter your email");
            return;
        }

        if (p.isEmpty()) {
            status.setText("Please enter your password");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            status.setText("Enter a valid email address");
            return;
        }

        showLoading(true);

        auth.signInWithEmailAndPassword(e, p)

                .addOnSuccessListener(result -> {

                    FirebaseUser user = result.getUser();

                    if (user != null) {

                        checkUserRole(user.getUid());

                    } else {

                        loginFailed("Login Failed");
                    }
                })

                .addOnFailureListener(error -> {

                    String errorMessage = "An unexpected error occurred. Please try again.";
                    if (error instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                        errorMessage = "Incorrect email or password";
                    } else if (error instanceof com.google.firebase.auth.FirebaseAuthInvalidUserException) {
                        String errorCode = ((com.google.firebase.auth.FirebaseAuthInvalidUserException) error).getErrorCode();
                        if ("ERROR_USER_DISABLED".equals(errorCode)) {
                            errorMessage = "Your account has been disabled. Please contact support.";
                        } else {
                            errorMessage = "Incorrect email or password";
                        }
                    } else if (error instanceof com.google.firebase.FirebaseNetworkException) {
                        errorMessage = "Check your internet connection";
                    } else if (error instanceof com.google.firebase.FirebaseTooManyRequestsException) {
                        errorMessage = "Too many attempts. Try again later";
                    }
                    
                    loginFailed(errorMessage);
                });
    }

    private void checkUserRole(String userid) {

        database.readUser(userid)

                .addOnSuccessListener(document -> {

                    if (!document.exists()) {

                        loginFailed("User profile not found");
                        return;
                    }

                    String role = document.getString("role");
                    String accountStatus = document.getString("status");

                    if (!"active".equals(accountStatus)) {

                        loginFailed("Your account has been disabled. Please contact support.");
                        return;
                    }

                    if ("admin".equals(role)) {

                        openDashboard(AdminDashboardActivity.class);

                    } else if ("customer".equals(role)) {

                        openDashboard(CustomerDashboardActivity.class);

                    } else if ("warehouse".equals(role)) {

                        openDashboard(WarehouseDashboardActivity.class);

                    } else {

                        loginFailed("Access denied. You do not have the required permissions.");
                    }
                })

                .addOnFailureListener(error -> {

                    if (error instanceof com.google.firebase.FirebaseNetworkException) {
                        loginFailed("Check your internet connection");
                    } else if (error.getMessage() != null && error.getMessage().toLowerCase().contains("permission")) {
                        loginFailed("You do not have permission to perform this action.");
                    } else {
                        loginFailed("An unexpected error occurred. Please try again.");
                    }
                });
    }

    private void openDashboard(Class<?> dashboard) {

        Intent intent = new Intent(this, dashboard);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    private void loginFailed(String message) {

        auth.signOut();
        showLoading(false);
        status.setText(message);
    }

    private void showLoading(boolean show) {

        login.setEnabled(!show);
        register.setEnabled(!show);
        forgot.setEnabled(!show);
        email.setEnabled(!show);
        password.setEnabled(!show);

        login.setText(show ? "Logging in..." : "Login");
    }

    private void openRegister() {

        Intent intent = new Intent(
                this, RegisterActivity.class);

        startActivity(intent);
    }

    private void openForgotPassword() {

        Intent intent = new Intent(
                this, ForgotPasswordActivity.class);

        startActivity(intent);
    }
}