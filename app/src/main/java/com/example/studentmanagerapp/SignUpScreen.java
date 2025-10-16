package com.example.studentmanagerapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.dao.UserDAO;
import com.example.studentmanagerapp.model.User;

public class SignUpScreen extends AppCompatActivity {

    private EditText txtName, txtUsername, txtEmail, txtPhone, txtPassword, txtConfirmPassword;
    private RadioGroup radioGroupGender;
    private RadioButton rbMale, rbFemale;
    private CheckBox chkMusic, chkSports, chkReading, chkGaming;
    private Spinner spnFaculty; // 🆕 Faculty dropdown
    private Button btnRegister, btnBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_screen2);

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
        spnFaculty = findViewById(R.id.spnFaculty);

        // Populate faculty dropdown
        ArrayAdapter<String> facultyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"ICT", "Business", "Education", "Theology"}
        );
        facultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFaculty.setAdapter(facultyAdapter);
    }

    private void handleRegistration() {
        String name = txtName.getText().toString().trim();
        String username = txtUsername.getText().toString().trim();
        String email = txtEmail.getText().toString().trim();
        String phone = txtPhone.getText().toString().trim();
        String password = txtPassword.getText().toString().trim();
        String confirmPassword = txtConfirmPassword.getText().toString().trim();
        String faculty = spnFaculty.getSelectedItem().toString(); // 🆕

        if (TextUtils.isEmpty(name)) { showAlert("Full name required!"); return; }
        if (TextUtils.isEmpty(username)) { showAlert("Username required!"); return; }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) { showAlert("Valid email required!"); return; }
        if (TextUtils.isEmpty(phone) || !phone.matches("\\d{10,15}")) { showAlert("Valid phone required!"); return; }
        if (TextUtils.isEmpty(password) || password.length() < 6) { showAlert("Password must be ≥ 6 characters!"); return; }
        if (!password.equals(confirmPassword)) { showAlert("Passwords do not match!"); return; }
        if (radioGroupGender.getCheckedRadioButtonId() == -1) { showAlert("Select gender!"); return; }

        String gender = ((RadioButton) findViewById(radioGroupGender.getCheckedRadioButtonId())).getText().toString();

        StringBuilder hobbies = new StringBuilder();
        if (chkMusic.isChecked()) hobbies.append("Music");
        if (chkSports.isChecked()) { if (hobbies.length() > 0) hobbies.append(", "); hobbies.append("Sports"); }
        if (chkReading.isChecked()) { if (hobbies.length() > 0) hobbies.append(", "); hobbies.append("Reading"); }
        if (chkGaming.isChecked()) { if (hobbies.length() > 0) hobbies.append(", "); hobbies.append("Gaming"); }

        UserDAO userDAO = new UserDAO(this);
        if (userDAO.getUserByUsername(username) != null) {
            showAlert("Username already exists!");
            return;
        }

        // 🆕 Use new constructor with faculty + createdBy = null for now
        User user = new User(username, name, email, phone, password, gender, hobbies.toString(), faculty, null);

        long id = userDAO.insertUser(user);

        if (id != -1) {
            showAlert("Registration successful!");
            startActivity(new Intent(SignUpScreen.this, LoginScreen.class));
            finish();
        } else {
            showAlert("Registration failed!");
        }
    }

    private void showAlert(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
