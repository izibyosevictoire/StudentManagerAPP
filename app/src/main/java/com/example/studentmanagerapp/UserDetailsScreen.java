package com.example.studentmanagerapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class UserDetailsScreen extends AppCompatActivity {

    private TextView lblFullNames, lblUsername, lblEmail, lblPhone, lblPassword, lblGender, lblHobbies;
    private TextView tvEmailClickable, tvPhoneClickable;
    private Button btnBackToLogin, btnViewAllUsers;
    private ImageView ivGenderIcon, ivCallIcon, ivEmailIcon;
    private CardView cardUserInfo, cardContactInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_details_screen);

        initializeViews();
        loadUserDetails();
        setupClickListeners();
    }

    private void initializeViews() {
        lblFullNames = findViewById(R.id.lblFullNames);
        lblUsername = findViewById(R.id.lblUsername);
        lblEmail = findViewById(R.id.lblEmail);
        lblPhone = findViewById(R.id.lblPhone);
        lblPassword = findViewById(R.id.lblPassword);
        lblGender = findViewById(R.id.lblGender);
        lblHobbies = findViewById(R.id.lblHobbies);

        tvEmailClickable = findViewById(R.id.tvEmailClickable);
        tvPhoneClickable = findViewById(R.id.tvPhoneClickable);

        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        btnViewAllUsers = findViewById(R.id.btnViewAllUsers);

        ivGenderIcon = findViewById(R.id.ivGenderIcon);
        ivCallIcon = findViewById(R.id.ivCallIcon);
        ivEmailIcon = findViewById(R.id.ivEmailIcon);

        cardUserInfo = findViewById(R.id.cardUserInfo);
        cardContactInfo = findViewById(R.id.cardContactInfo);
    }

    private void setupClickListeners() {
        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(UserDetailsScreen.this, LoginScreen.class);
            startActivity(intent);
            finish();
        });

        btnViewAllUsers.setOnClickListener(v -> {
            Intent intent = new Intent(UserDetailsScreen.this, UserListActivity.class);
            startActivity(intent);
        });

        // IMPLICIT INTENT: Phone Call
        tvPhoneClickable.setOnClickListener(v -> {
            String phone = tvPhoneClickable.getText().toString();
            if (!phone.equals("N/A") && !phone.isEmpty()) {
                makePhoneCall(phone);
            } else {
                Toast.makeText(this, "No phone number available", Toast.LENGTH_SHORT).show();
            }
        });

        ivCallIcon.setOnClickListener(v -> tvPhoneClickable.performClick());

        // IMPLICIT INTENT: Email
        tvEmailClickable.setOnClickListener(v -> {
            String email = tvEmailClickable.getText().toString();
            if (!email.equals("N/A") && !email.isEmpty()) {
                sendEmail(email);
            } else {
                Toast.makeText(this, "No email address available", Toast.LENGTH_SHORT).show();
            }
        });

        ivEmailIcon.setOnClickListener(v -> tvEmailClickable.performClick());
    }

    private void loadUserDetails() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("username")) {
            String username = intent.getStringExtra("username");
            String fullname = intent.getStringExtra("fullname");
            String email = intent.getStringExtra("email");
            String phone = intent.getStringExtra("phone");
            String password = intent.getStringExtra("password");
            String gender = intent.getStringExtra("gender");
            String hobbies = intent.getStringExtra("hobbies");

            displayUserData(fullname, username, email, phone, password, gender, hobbies);
        } else {
            Toast.makeText(this, "No user data found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayUserData(String fullName, String username, String email,
                                 String phone, String password, String gender, String hobbies) {
        lblFullNames.setText(fullName);
        lblUsername.setText("@" + username);
        lblEmail.setText("Email: " + email);
        lblPhone.setText("Phone: " + phone);
        lblPassword.setText("Password: " + maskPassword(password));
        lblGender.setText("Gender: " + gender);
        lblHobbies.setText("Hobbies: " + hobbies);

        // Set clickable fields
        tvEmailClickable.setText(email);
        tvPhoneClickable.setText(phone);

        // Set gender icon
        if (gender.equalsIgnoreCase("Male")) {
            ivGenderIcon.setImageResource(android.R.drawable.ic_menu_myplaces);
        } else if (gender.equalsIgnoreCase("Female")) {
            ivGenderIcon.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    // IMPLICIT INTENT: Make phone call
    private void makePhoneCall(String phoneNumber) {
        Intent callIntent = new Intent(Intent.ACTION_DIAL);
        callIntent.setData(Uri.parse("tel:" + phoneNumber));

        try {
            startActivity(callIntent);
            Toast.makeText(this, "Opening dialer...", Toast.LENGTH_SHORT).show();
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No phone app found", Toast.LENGTH_SHORT).show();
        }
    }

    // IMPLICIT INTENT: Send email
    private void sendEmail(String emailAddress) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:" + emailAddress));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Hello from Afro App");
        emailIntent.putExtra(Intent.EXTRA_TEXT, "Hi,\n\nI wanted to reach out to you.\n\nBest regards");

        try {
            startActivity(Intent.createChooser(emailIntent, "Send email using..."));
            Toast.makeText(this, "Opening email app...", Toast.LENGTH_SHORT).show();
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private String maskPassword(String password) {
        if (password == null || password.equals("N/A")) return "N/A";
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < password.length(); i++) {
            masked.append("•");
        }
        return masked.toString();
    }
}