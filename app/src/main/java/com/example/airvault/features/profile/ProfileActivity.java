package com.example.airvault.features.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.airvault.MainActivity;
import com.example.airvault.R;
import com.example.airvault.core.FirebaseConfig;
import com.example.airvault.database.Database;
import com.example.airvault.models.User;

import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    EditText name;
    TextView email, role, account, date, status;
    Button update, back;
    ProgressBar loading;

    FirebaseAuth auth;
    Database database;

    String userid;
    boolean profileLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();

        auth = FirebaseConfig.getAuthentication();
        database = new Database();

        if (auth.getCurrentUser() == null) {
            openLogin();
            return;
        }

        userid = auth.getCurrentUser().getUid();

        update.setOnClickListener(v -> updateProfile());

        back.setOnClickListener(v -> finish());

        loadProfile();
    }

    private void initializeViews() {

        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        role = findViewById(R.id.role);
        account = findViewById(R.id.account);
        date = findViewById(R.id.date);
        status = findViewById(R.id.status);

        update = findViewById(R.id.update);
        back = findViewById(R.id.back);
        loading = findViewById(R.id.loading);
    }

    private void loadProfile() {

        showLoading(true);

        database.readUser(userid)

                .addOnSuccessListener(document -> {

                    User user = document.toObject(User.class);

                    if (user == null
                            || !"active".equals(user.getStatus())) {

                        auth.signOut();
                        openLogin();
                        return;
                    }

                    String userRole = user.getRole();

                    if (!"admin".equals(userRole)
                            && !"customer".equals(userRole)
                            && !"warehouse".equals(userRole)) {

                        auth.signOut();
                        openLogin();
                        return;
                    }

                    name.setText(user.getName());
                    email.setText(user.getEmail());
                    role.setText(user.getRole());
                    account.setText(user.getStatus());

                    if (user.getRegistrationDate() != null) {

                        SimpleDateFormat format =
                                new SimpleDateFormat(
                                        "dd MMM yyyy",
                                        Locale.getDefault());

                        date.setText(format.format(
                                user.getRegistrationDate().toDate()));
                    }

                    profileLoaded = true;

                    showLoading(false);
                })

                .addOnFailureListener(error -> {

                    showLoading(false);

                    showMessage(
                            "Unable to load profile. Check connection.",
                            false);
                });
    }

    private void updateProfile() {

        String n = name.getText().toString().trim();

        if (!profileLoaded) {
            return;
        }

        if (n.isEmpty()) {

            showMessage("Enter your name", false);
            return;
        }

        showLoading(true);

        database.updateName(userid, n)

                .addOnSuccessListener(result -> {

                    showLoading(false);

                    showMessage(
                            "Profile updated successfully",
                            true);
                })

                .addOnFailureListener(error -> {

                    showLoading(false);

                    showMessage(
                            "Unable to update profile",
                            false);
                });
    }

    private void showLoading(boolean show) {

        loading.setVisibility(
                show ? View.VISIBLE : View.GONE);

        name.setEnabled(!show && profileLoaded);
        update.setEnabled(!show && profileLoaded);
        back.setEnabled(!show);
    }

    private void showMessage(String message, boolean success) {

        status.setText(message);

        status.setTextColor(
                ContextCompat.getColor(this,
                        success ? R.color.success : R.color.error));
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