package com.example.studentmanagerapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.Faculty;

public class FacultyDetailsActivity extends AppCompatActivity {

    private TextView lblFacultyName, lblDeanName;
    private Button btnBackToStudents, btnViewStudents;
    private TextView lblCreatedBy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculty_details);

        lblFacultyName = findViewById(R.id.lblFacultyName);
        lblDeanName = findViewById(R.id.lblDeanName);
        lblCreatedBy = findViewById(R.id.lblCreatedBy);
        btnBackToStudents = findViewById(R.id.btnBackToStudents);
        btnViewStudents = findViewById(R.id.btnViewStudents);

        int facultyId = getIntent().getIntExtra("faculty_id", -1);

        if (facultyId != -1) {
            loadFacultyDetails(facultyId);
        } else {
            Toast.makeText(this, "Faculty not found!", Toast.LENGTH_SHORT).show();
        }


		btnBackToStudents.setOnClickListener(v -> finish());

        btnViewStudents.setOnClickListener(v -> {
            if (facultyId != -1) {
                Intent i = new Intent(FacultyDetailsActivity.this, StudentListActivity.class);
                i.putExtra("faculty_id", facultyId);
                startActivity(i);
            }
        });
    }

    private void loadFacultyDetails(int facultyId) {
        DBHelper dbHelper = new DBHelper(this);
        Faculty faculty = dbHelper.getFacultyById(facultyId);

        if (faculty != null) {
            lblFacultyName.setText("Faculty: " + faculty.getFacultyName());
            lblDeanName.setText("Dean: " + faculty.getDeanName());
            // Resolve creator username
            com.example.studentmanagerapp.dao.UserDAO userDAO = new com.example.studentmanagerapp.dao.UserDAO(this);
            com.example.studentmanagerapp.model.User creator = userDAO.getUserById(faculty.getCreatedBy());
            String creatorLabel = creator != null ? creator.getUsername() + " (id=" + creator.getId() + ")" : String.valueOf(faculty.getCreatedBy());
            lblCreatedBy.setText("Created by: " + creatorLabel);
        } else {
            Toast.makeText(this, "Faculty details not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
