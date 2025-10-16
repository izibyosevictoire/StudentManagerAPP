package com.example.studentmanagerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.studentmanagerapp.dao.UserDAO;
import com.example.studentmanagerapp.model.User;

public class LoginScreen extends AppCompatActivity {

    private EditText txtLoginUsername, txtLoginPassword;
    private Button btnLogin, btnGoToSignUp, btnViewAllUsers;
    private CheckBox chkRememberMe;
    private Switch switchNightMode;
    private LinearLayout mainLayout, headerLayout;
    private TextView lblLogin, lblHeader, lblVisitAUCA;
    private SharedPreferences sharedPreferences;
    private boolean isNightMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_screen);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        initializeViews();
        loadSavedPreferences();
        loadRememberedCredentials();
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

        btnGoToSignUp.setOnClickListener(v ->
                startActivity(new Intent(LoginScreen.this, SignUpScreen.class)));

        btnViewAllUsers.setOnClickListener(v ->
                startActivity(new Intent(LoginScreen.this, UserListActivity.class)));

        switchNightMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isNightMode = isChecked;
            applyTheme(isNightMode);
            saveNightModePreference(isNightMode);
        });

        lblVisitAUCA.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://auca.ac.rw/"));
            startActivity(browserIntent);
        });
    }

    private void handleLogin() {
        String username = txtLoginUsername.getText().toString().trim();
        String password = txtLoginPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            showAlert("Enter username and password!");
            return;
        }

        UserDAO userDAO = new UserDAO(this);
        User user = userDAO.validateLogin(username, password);

        if (user == null) {
            showAlert("Invalid username or password!");
            return;
        }

        // Save session info
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("logged_in_user_id", user.getId());
        editor.putString("logged_in_username", user.getUsername());
        editor.apply();

        handleRememberMe(username, password);
        showAlert("Login successful!");

        Intent intent = new Intent(LoginScreen.this, StudentListActivity.class);
        intent.putExtra("user_id", user.getId());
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
            mainLayout.setBackgroundColor(0xFF000000);
            headerLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.dark_green));
        } else {
            mainLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.cardview_light_background));
            headerLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_green));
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
            txtLoginUsername.setText(sharedPreferences.getString("remembered_username", ""));
            txtLoginPassword.setText(sharedPreferences.getString("remembered_password", ""));
            chkRememberMe.setChecked(true);
        }
    }

    private void showAlert(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
