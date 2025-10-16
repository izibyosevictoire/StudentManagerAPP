package com.example.studentmanagerapp;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.Faculty;

import java.util.List;

public class AddCourseActivity extends AppCompatActivity {

    private EditText edtCourseName;
    private Spinner spinnerFaculty;
    private Button btnSaveCourse;
    private Button btnBackToStudents;
    private DBHelper dbHelper;
    private int loggedInUserId;
    private int preselectedFacultyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        dbHelper = new DBHelper(this);

        edtCourseName = findViewById(R.id.edtCourseName);
        spinnerFaculty = findViewById(R.id.spinnerFaculty);
        btnSaveCourse = findViewById(R.id.btnSaveCourse);
        btnBackToStudents = findViewById(R.id.btnBackToStudents);

        loggedInUserId = getIntent().getIntExtra("user_id", -1);
        preselectedFacultyId = getIntent().getIntExtra("faculty_id", -1);
        if (loggedInUserId == -1) {
            SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            loggedInUserId = sp.getInt("logged_in_user_id", -1);
        }

        loadFaculties();

        btnSaveCourse.setOnClickListener(v -> saveCourse());

        btnBackToStudents.setOnClickListener(v -> {
            startActivity(new Intent(AddCourseActivity.this, StudentListActivity.class));
            finish();
        });
    }

    private void loadFaculties() {
        List<Faculty> faculties = dbHelper.getAllFaculties();
        java.util.List<String> names = new java.util.ArrayList<>();
        int preselectIndex = -1;
        for (int i = 0; i < faculties.size(); i++) {
            Faculty f = faculties.get(i);
            names.add(f.getFacultyName());
            if (preselectedFacultyId != -1 && f.getFacultyId() == preselectedFacultyId) {
                preselectIndex = i;
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                names
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFaculty.setAdapter(adapter);
        if (preselectIndex != -1) {
            spinnerFaculty.setSelection(preselectIndex);
        }
    }

    private void saveCourse() {
        String courseName = edtCourseName.getText().toString().trim();
        int facultyIndex = spinnerFaculty.getSelectedItemPosition();

        if (courseName.isEmpty()) {
            Toast.makeText(this, "Course name is required", Toast.LENGTH_SHORT).show();
            return;
        }
        if (facultyIndex == -1) {
            Toast.makeText(this, "Select a Faculty", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Faculty> faculties = dbHelper.getAllFaculties();
        int facultyId = faculties.get(facultyIndex).getFacultyId();

        long result = dbHelper.addCourse(courseName, facultyId, loggedInUserId);

        if (result != -1) {
            Toast.makeText(this, "Course added successfully", Toast.LENGTH_SHORT).show();
			startActivity(new Intent(AddCourseActivity.this, CourseListActivity.class)
					.putExtra("faculty_id", getIntent().getIntExtra("faculty_id", -1)));
			finish();
        } else {
            Toast.makeText(this, "Error adding course", Toast.LENGTH_SHORT).show();
        }
    }
}
