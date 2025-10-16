package com.example.studentmanagerapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.dao.UserDAO;
import com.example.studentmanagerapp.model.User;

public class UserDetailsScreen extends AppCompatActivity {

    private TextView lblUsername, lblFullname, lblEmail, lblPhone, lblGender, lblHobbies;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_details_screen);

        lblUsername = findViewById(R.id.lblUsername);
        lblFullname = findViewById(R.id.lblFullname);
        lblEmail = findViewById(R.id.lblEmail);
        lblPhone = findViewById(R.id.lblPhone);
        lblGender = findViewById(R.id.lblGender);
        lblHobbies = findViewById(R.id.lblHobbies);

        Button btnBackToLogin = findViewById(R.id.btnBackToLogin);
        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(UserDetailsScreen.this, LoginScreen.class);
            startActivity(intent);
            finish();
        });

        Button btnViewAllUsers = findViewById(R.id.btnViewAllUsers);
        btnViewAllUsers.setOnClickListener(v -> {
            Intent intent = new Intent(UserDetailsScreen.this, UserListActivity.class);
            startActivity(intent);
        });

        Button btnBackToStudents = findViewById(R.id.btnBackToStudents);
        btnBackToStudents.setOnClickListener(v -> {
            Intent i = new Intent(UserDetailsScreen.this, StudentListActivity.class);
            startActivity(i);
            finish();
        });

        int userId = getIntent().getIntExtra("userId", -1);
        if (userId != -1) loadUserDetails(userId);
        else Toast.makeText(this, "User not found!", Toast.LENGTH_SHORT).show();
    }


    private void loadUserDetails(int userId) {
        UserDAO userDAO = new UserDAO(this);
        User user = userDAO.getUserById(userId);

        if (user != null) {
            lblUsername.setText(user.getUsername());
            lblFullname.setText(user.getName());
            lblEmail.setText(user.getEmail());
            lblPhone.setText(user.getPhone());
            lblGender.setText(user.getGender());
            lblHobbies.setText(user.getHobbies());
        } else {
            Toast.makeText(this, "User details not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
