package com.example.studentmanagerapp;


import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.HashSet;
import java.util.Set;

public class LoginScreen extends AppCompatActivity {

    private EditText txtLoginUsername, txtLoginPassword;
    private Button btnLogin, btnGoToSignUp, btnViewAllUsers;
    private CheckBox chkRememberMe;
    private Switch switchNightMode;
    private TextView lblLogin, lblHeader, lblVisitAUCA;
    private LinearLayout mainLayout, headerLayout;
    private SharedPreferences sharedPreferences;
    private boolean isNightMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_screen);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Initialize UI
        initializeViews();

        // Load saved preferences
        loadSavedPreferences();

        // Load remembered credentials
        loadRememberedCredentials();

        // Set click listeners
        setClickListeners();
    }

    private void initializeViews() {
        txtLoginUsername = findViewById(R.id.txtLoginUsername);
        txtLoginPassword = findViewById(R.id.txtLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToSignUp = findViewById(R.id.btnGoToSignUp);
        btnViewAllUsers = findViewById(R.id.btnViewAllUsers);
        chkRememberMe = findViewById(R.id.chkRememberMe);
        switchNightMode = findViewById(R.id.switchNightMode);
        lblLogin = findViewById(R.id.lblLogin);
        lblHeader = findViewById(R.id.lblHeader);
        lblVisitAUCA = findViewById(R.id.lblVisitAUCA);
        mainLayout = findViewById(R.id.mainLayout);
        headerLayout = findViewById(R.id.headerLayout);
    }

    private void setClickListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());

        btnGoToSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginScreen.this, SignUpScreen.class);
            startActivity(intent);
        });

        btnViewAllUsers.setOnClickListener(v -> {
            Intent intent = new Intent(LoginScreen.this, UserListActivity.class);
            startActivity(intent);
        });

        lblVisitAUCA.setOnClickListener(v -> openAUCAWebsite());

        switchNightMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isNightMode = isChecked;
            applyTheme(isNightMode);
            saveNightModePreference(isNightMode);
        });
    }

    private void handleLogin() {
        String username = txtLoginUsername.getText().toString().trim();
        String password = txtLoginPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            showAlert("Enter username and password!");
            return;
        }

        Set<String> users = sharedPreferences.getStringSet("registered_users", new HashSet<>());
        if (!users.contains(username)) {
            showAlert("User not found!");
            return;
        }

        String storedPassword = sharedPreferences.getString(username + "_password", "");
        if (!password.equals(storedPassword)) {
            showAlert("Incorrect password!");
            return;
        }

        handleRememberMe(username, password);

        // Redirect to UserDetailsScreen with all info
        Intent intent = new Intent(LoginScreen.this, UserDetailsScreen.class);
        intent.putExtra("username", username);
        intent.putExtra("fullname", sharedPreferences.getString(username + "_fullname", "N/A"));
        intent.putExtra("email", sharedPreferences.getString(username + "_email", "N/A"));
        intent.putExtra("phone", sharedPreferences.getString(username + "_phone", "N/A"));
        intent.putExtra("password", sharedPreferences.getString(username + "_password", "N/A"));
        intent.putExtra("gender", sharedPreferences.getString(username + "_gender", "N/A"));
        intent.putExtra("hobbies", sharedPreferences.getString(username + "_hobbies", "N/A"));

        startActivity(intent);
        finish();
    }


    private void handleRememberMe(String username, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        if (chkRememberMe.isChecked()) {
            editor.putBoolean("remember_me", true);
            editor.putString("remembered_username", username);
            editor.putString("remembered_password", password);
        } else {
            editor.putBoolean("remember_me", false);
            editor.remove("remembered_username");
            editor.remove("remembered_password");
        }

        editor.apply();
    }

    private void applyTheme(boolean nightMode) {
        if (nightMode) {
            mainLayout.setBackgroundColor(Color.BLACK);
            headerLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.dark_green));
            lblHeader.setTextColor(Color.WHITE);
            lblLogin.setTextColor(Color.WHITE);
            txtLoginUsername.setTextColor(Color.WHITE);
            txtLoginUsername.setHintTextColor(Color.GRAY);
            txtLoginPassword.setTextColor(Color.WHITE);
            txtLoginPassword.setHintTextColor(Color.GRAY);
            chkRememberMe.setTextColor(Color.WHITE);
            lblVisitAUCA.setTextColor(Color.CYAN);
        } else {
            mainLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.cardview_light_background));
            headerLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_green));
            lblHeader.setTextColor(Color.BLACK);
            lblLogin.setTextColor(Color.BLACK);
            txtLoginUsername.setTextColor(Color.BLACK);
            txtLoginUsername.setHintTextColor(Color.GRAY);
            txtLoginPassword.setTextColor(Color.BLACK);
            txtLoginPassword.setHintTextColor(Color.GRAY);
            chkRememberMe.setTextColor(Color.BLACK);
            lblVisitAUCA.setTextColor(Color.parseColor("#2196F3"));
        }
    }

    private void saveNightModePreference(boolean nightMode) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("night_mode", nightMode);
        editor.apply();
    }

    private void loadSavedPreferences() {
        isNightMode = sharedPreferences.getBoolean("night_mode", false);
        switchNightMode.setChecked(isNightMode);
        applyTheme(isNightMode);
    }

    private void loadRememberedCredentials() {
        boolean rememberMe = sharedPreferences.getBoolean("remember_me", false);
        if (rememberMe) {
            String rememberedUsername = sharedPreferences.getString("remembered_username", "");
            String rememberedPassword = sharedPreferences.getString("remembered_password", "");
            txtLoginUsername.setText(rememberedUsername);
            txtLoginPassword.setText(rememberedPassword);
            chkRememberMe.setChecked(true);
        }
    }

    private void openAUCAWebsite() {
        Intent aucaIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.auca.ac.rw"));
        try {
            startActivity(aucaIntent);
        } catch (android.content.ActivityNotFoundException ex) {
            showAlert("No web browser installed");
        }
    }

    private void showAlert(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
