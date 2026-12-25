package com.example.airvault.features.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.airvault.R;
import com.example.airvault.core.FirebaseConfig;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText email;
    Button reset;
    TextView status, login;
    ProgressBar loading;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initializeViews();

        auth = FirebaseConfig.getAuthentication();

        reset.setOnClickListener(v -> resetPassword());

        login.setOnClickListener(v -> finish());
    }

    private void initializeViews() {

        email = findViewById(R.id.email);
        reset = findViewById(R.id.reset);
        status = findViewById(R.id.status);
        login = findViewById(R.id.login);
        loading = findViewById(R.id.loading);
    }

    private void resetPassword() {

        String e = email.getText().toString().trim();

        status.setText("");

        if (e.isEmpty()) {

            showMessage("Please enter your email", false);
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {

            showMessage("Enter a valid email address", false);
            return;
        }

        showLoading(true);

        auth.sendPasswordResetEmail(e)

                .addOnSuccessListener(result -> {

                    showLoading(false);

                    showResetMessage();
                })

                .addOnFailureListener(error -> {

                    showLoading(false);

                    if (error instanceof FirebaseNetworkException) {

                        showMessage(
                                "Check your internet connection",
                                false);

                    } else if (error instanceof FirebaseAuthInvalidUserException) {

                        showResetMessage();

                    } else {

                        showMessage(
                                "Unable to send reset link. Try again later.",
                                false);
                    }
                });
    }

    private void showResetMessage() {

        showMessage(
                "If your email is registered, you will receive a password reset link.",
                true);
    }

    private void showMessage(String message, boolean success) {

        status.setText(message);

        status.setTextColor(
                ContextCompat.getColor(this,
                        success ? R.color.success : R.color.error));
    }

    private void showLoading(boolean show) {

        loading.setVisibility(
                show ? View.VISIBLE : View.GONE);

        email.setEnabled(!show);
        reset.setEnabled(!show);
        login.setEnabled(!show);
    }
}