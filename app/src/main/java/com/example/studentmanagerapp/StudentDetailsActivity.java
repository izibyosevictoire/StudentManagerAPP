package com.example.studentmanagerapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.Student;

public class StudentDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_details);

        TextView txtName = findViewById(R.id.txtStudentName);
        TextView txtGender = findViewById(R.id.txtStudentGender);
        TextView txtFaculty = findViewById(R.id.txtStudentFaculty);
		TextView txtCreatedBy = findViewById(R.id.txtCreatedBy);
        Button btnViewEnrollments = findViewById(R.id.btnViewEnrollments);
        Button btnEnrollCourses = findViewById(R.id.btnEnrollCourses);
		Button btnBack = findViewById(R.id.btnBack);

        int studentId = getIntent().getIntExtra("student_id", -1);
        if (studentId == -1) {
            Toast.makeText(this, "Student not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        DBHelper dbHelper = new DBHelper(this);
		Student student = dbHelper.getStudentById(studentId);
        if (student == null) {
            Toast.makeText(this, "Student not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtName.setText(student.getName());
        txtGender.setText(student.getGender());
        txtFaculty.setText(student.getFacultyName());

		// Resolve username of creator
		com.example.studentmanagerapp.dao.UserDAO userDAO = new com.example.studentmanagerapp.dao.UserDAO(this);
		com.example.studentmanagerapp.model.User creator = userDAO.getUserById(student.getCreatedBy());
		String creatorLabel = creator != null ? creator.getUsername() + " (id=" + creator.getId() + ")" : String.valueOf(student.getCreatedBy());
		txtCreatedBy.setText("Created by: " + creatorLabel);

        btnViewEnrollments.setOnClickListener(v -> {
            Intent i = new Intent(StudentDetailsActivity.this, StudentCoursesActivity.class);
            i.putExtra("student_id", studentId);
            startActivity(i);
        });

        btnEnrollCourses.setOnClickListener(v -> {
            Intent i = new Intent(StudentDetailsActivity.this, EnrollStudentActivity.class);
            i.putExtra("student_id", studentId);
            startActivity(i);
        });

		btnBack.setOnClickListener(v -> finish());
    }
}


