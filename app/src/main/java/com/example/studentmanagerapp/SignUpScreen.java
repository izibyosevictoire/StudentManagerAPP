package com.example.studentmanagerapp;



import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class SignUpScreen extends AppCompatActivity {

    private EditText txtName, txtUsername, txtEmail, txtPhone, txtPassword, txtConfirmPassword;
    private RadioGroup radioGroupGender;
    private RadioButton rbMale, rbFemale;
    private CheckBox chkMusic, chkSports, chkReading, chkGaming;
    private Button btnRegister, btnBackToLogin;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_screen2);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        initializeViews();

        btnRegister.setOnClickListener(v -> handleRegistration());
        btnBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(SignUpScreen.this, LoginScreen.class));
            finish();
        });
    }

    private void initializeViews() {
        txtName = findViewById(R.id.txtName);
        txtUsername = findViewById(R.id.txtUsername);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        txtPassword = findViewById(R.id.txtPassword);
        txtConfirmPassword = findViewById(R.id.txtConfirmPassword);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        chkMusic = findViewById(R.id.chkMusic);
        chkSports = findViewById(R.id.chkSports);
        chkReading = findViewById(R.id.chkReading);
        chkGaming = findViewById(R.id.chkGaming);
        btnRegister = findViewById(R.id.btnRegister);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
    }

    private void handleRegistration() {
        String name = txtName.getText().toString().trim();
        String username = txtUsername.getText().toString().trim();
        String email = txtEmail.getText().toString().trim();
        String phone = txtPhone.getText().toString().trim();
        String password = txtPassword.getText().toString().trim();
        String confirmPassword = txtConfirmPassword.getText().toString().trim();

        // Validations
        if (TextUtils.isEmpty(name)) { showAlert("Full name required!"); return; }
        if (TextUtils.isEmpty(username)) { showAlert("Username required!"); return; }
        if (isUsernameExists(username)) { showAlert("Username already exists!"); return; }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) { showAlert("Valid email required!"); return; }
        if (TextUtils.isEmpty(phone) || !isValidPhoneNumber(phone)) { showAlert("Valid phone required!"); return; }
        if (TextUtils.isEmpty(password) || password.length() < 6) { showAlert("Password must be ≥ 6 characters!"); return; }
        if (!password.equals(confirmPassword)) { showAlert("Passwords do not match!"); return; }
        if (radioGroupGender.getCheckedRadioButtonId() == -1) { showAlert("Select gender!"); return; }
        if (!chkMusic.isChecked() && !chkSports.isChecked() && !chkReading.isChecked() && !chkGaming.isChecked()) { showAlert("Select at least one hobby!"); return; }

        String gender = ((RadioButton)findViewById(radioGroupGender.getCheckedRadioButtonId())).getText().toString();

        StringBuilder hobbies = new StringBuilder();
        if (chkMusic.isChecked()) hobbies.append("Music");
        if (chkSports.isChecked()) { if (hobbies.length()>0) hobbies.append(", "); hobbies.append("Sports"); }
        if (chkReading.isChecked()) { if (hobbies.length()>0) hobbies.append(", "); hobbies.append("Reading"); }
        if (chkGaming.isChecked()) { if (hobbies.length()>0) hobbies.append(", "); hobbies.append("Gaming"); }

        // Save user data
        saveUserData(username, name, email, phone, password, gender, hobbies.toString());

        showAlert("Registration successful!");
        startActivity(new Intent(SignUpScreen.this, LoginScreen.class));
        finish();
    }

    private void saveUserData(String username, String name, String email,
                              String phone, String password, String gender, String hobbies) {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // CRITICAL FIX: Remove the old set first, then add the new one
        Set<String> registeredUsers = sharedPreferences.getStringSet("registered_users", new HashSet<>());
        Set<String> updatedUsers = new HashSet<>(registeredUsers);
        updatedUsers.add(username);

        // Remove old set first (important!)
        editor.remove("registered_users");
        editor.commit(); // Use commit() to ensure it's removed immediately

        // Now add the updated set
        editor.putStringSet("registered_users", updatedUsers);

        // Save user-specific data
        editor.putString(username + "_fullname", name);
        editor.putString(username + "_email", email);
        editor.putString(username + "_phone", phone);
        editor.putString(username + "_password", password);
        editor.putString(username + "_gender", gender);
        editor.putString(username + "_hobbies", hobbies);

        editor.commit(); // Use commit() instead of apply() for immediate save

        // DEBUG: Verify it was saved
        Set<String> verify = sharedPreferences.getStringSet("registered_users", new HashSet<>());
        Toast.makeText(this, "Saved! Total users: " + verify.size(), Toast.LENGTH_LONG).show();
    }

    private boolean isValidPhoneNumber(String phone) {
        return phone.replaceAll("[\\D]", "").matches("\\d{10,15}");
    }

    private boolean isUsernameExists(String username) {
        Set<String> users = sharedPreferences.getStringSet("registered_users", new HashSet<>());
        return users.contains(username);
    }

    private void showAlert(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

}
