package com.example.airvault.models;

import com.google.firebase.Timestamp;

public class User {

    private String name;
    private String email;
    private String role;
    private String status;
    private Timestamp registrationDate;

    public User() {
    }

    public User(String name, String email,
                String role, String status,
                Timestamp registrationDate) {

        this.name = name;
        this.email = email;
        this.role = role;
        this.status = status;
        this.registrationDate = registrationDate;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    public Timestamp getRegistrationDate() {
        return registrationDate;
    }
}