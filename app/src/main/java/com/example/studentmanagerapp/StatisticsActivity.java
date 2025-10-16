package com.example.studentmanagerapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.dao.UserDAO;

public class StatisticsActivity extends AppCompatActivity {

    private TextView lblTotalUsers, lblMaleUsers, lblFemaleUsers, lblMostCommonHobby;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        lblTotalUsers = findViewById(R.id.lblTotalUsers);
        lblMaleUsers = findViewById(R.id.lblMaleUsers);
        lblFemaleUsers = findViewById(R.id.lblFemaleUsers);
        lblMostCommonHobby = findViewById(R.id.lblMostCommonHobby);
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            finish();
        });

        loadStatistics();
    }

    private void loadStatistics() {
        UserDAO userDAO = new UserDAO(this);

        lblTotalUsers.setText("Total Users: " + userDAO.getUserCount());
        lblMaleUsers.setText("Male Users: " + userDAO.getGenderCount("Male"));
        lblFemaleUsers.setText("Female Users: " + userDAO.getGenderCount("Female"));
        lblMostCommonHobby.setText("Most Common Hobby: " + userDAO.getMostCommonHobby());
    }
}
