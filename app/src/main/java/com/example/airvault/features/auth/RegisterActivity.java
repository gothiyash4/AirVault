package com.example.airvault.features.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.airvault.MainActivity;
import com.example.airvault.R;
import com.example.airvault.core.FirebaseConfig;
import com.example.airvault.database.Database;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RegisterActivity extends AppCompatActivity {

    EditText name, email, password, confirm;
    Button register;
    TextView status, login;
    ProgressBar loading;

    FirebaseAuth auth;
    Database database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initializeViews();

        auth = FirebaseConfig.getAuthentication();
        database = new Database();

        register.setOnClickListener(v -> registerUser());

        login.setOnClickListener(v -> openLogin());
    }

    private void initializeViews() {

        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirm = findViewById(R.id.confirm);

        register = findViewById(R.id.register);
        status = findViewById(R.id.status);
        login = findViewById(R.id.login);
        loading = findViewById(R.id.loading);
    }

    private void registerUser() {

        String n = name.getText().toString().trim();
        String e = email.getText().toString().trim();
        String p = password.getText().toString();
        String c = confirm.getText().toString();

        status.setText("");

        if (n.isEmpty()) {
            status.setText("Please enter your name");
            return;
        }

        if (e.isEmpty()) {
            status.setText("Please enter your email");
            return;
        }

        if (p.isEmpty()) {
            status.setText("Please enter your password");
            return;
        }

        if (c.isEmpty()) {
            status.setText("Please confirm your password");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {

            status.setText("Enter a valid email address");
            return;
        }

        if (p.length() < 6) {

            status.setText("Password must contain at least 6 characters");
            return;
        }

        if (!p.equals(c)) {

            status.setText("Passwords do not match");
            return;
        }

        showLoading(true);

        auth.createUserWithEmailAndPassword(e, p)

                .addOnSuccessListener(result -> {

                    FirebaseUser user = result.getUser();

                    if (user == null) {
                        showLoading(false);
                        status.setText("Registration failed");
                        return;
                    }

                    saveUser(user, n);
                })

                .addOnFailureListener(error -> {

                    showLoading(false);
                    
                    String errorMessage = "An unexpected error occurred. Please try again.";
                    if (error instanceof com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                        errorMessage = "Email is already registered";
                    } else if (error instanceof com.google.firebase.auth.FirebaseAuthWeakPasswordException) {
                        errorMessage = "Password must contain at least 6 characters";
                    } else if (error instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                        errorMessage = "Enter a valid email address";
                    } else if (error instanceof com.google.firebase.FirebaseNetworkException) {
                        errorMessage = "Check your internet connection";
                    } else if (error instanceof com.google.firebase.FirebaseTooManyRequestsException) {
                        errorMessage = "Too many attempts. Try again later";
                    }
                    
                    status.setText(errorMessage);
                });
    }

    private void saveUser(FirebaseUser user, String name) {

        database.insertUser(
                        user.getUid(),
                        name,
                        user.getEmail())

                .addOnSuccessListener(result -> {

                    showLoading(false);

                    auth.signOut();

                    Toast.makeText(
                            this,
                            "Registration Successful",
                            Toast.LENGTH_SHORT
                    ).show();

                    openLogin();
                })

                .addOnFailureListener(error -> {

                    user.delete().addOnCompleteListener(task -> {

                        auth.signOut();
                        showLoading(false);

                        if (task.isSuccessful()) {

                            status.setText(
                                    "Registration failed. Please try again.");

                        } else {

                            status.setText(
                                    "Profile setup failed. Contact support.");
                        }
                    });
                });
    }

    private void showLoading(boolean show) {

        loading.setVisibility(
                show ? View.VISIBLE : View.GONE);

        register.setEnabled(!show);
        login.setEnabled(!show);

        name.setEnabled(!show);
        email.setEnabled(!show);
        password.setEnabled(!show);
        confirm.setEnabled(!show);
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