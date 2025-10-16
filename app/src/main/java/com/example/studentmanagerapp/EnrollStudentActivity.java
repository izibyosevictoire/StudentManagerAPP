package com.example.studentmanagerapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.Course;
import com.example.studentmanagerapp.model.Student;

import java.util.ArrayList;
import java.util.List;

public class EnrollStudentActivity extends AppCompatActivity {

    private ListView listViewCourses;
    private Button btnEnroll;
    private Button btnBackToStudents;
    private DBHelper dbHelper;
    private int studentId;
    private List<String> facultyCourseNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enroll_student);

        listViewCourses = findViewById(R.id.listViewCourses);
        btnEnroll = findViewById(R.id.btnEnroll);
        btnBackToStudents = findViewById(R.id.btnBackToStudents);
        dbHelper = new DBHelper(this);

        studentId = getIntent().getIntExtra("student_id", -1);
        if (studentId == -1) {
            Toast.makeText(this, "Student not found!", Toast.LENGTH_SHORT).show();
            finish();
        }

        loadCourses();

        btnEnroll.setOnClickListener(v -> enrollSelectedCourses());
		btnBackToStudents.setOnClickListener(v -> finish());
    }

    private void loadCourses() {
        Student student = dbHelper.getAllStudents().stream()
                .filter(s -> s.getStudentId() == studentId)
                .findFirst()
                .orElse(null);

        if (student == null) return;

        facultyCourseNames = dbHelper.getCoursesByFaculty(student.getFacultyId());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_multiple_choice,
                facultyCourseNames);

        listViewCourses.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        listViewCourses.setAdapter(adapter);
    }

    private void enrollSelectedCourses() {
        for (int i = 0; i < listViewCourses.getCount(); i++) {
            if (listViewCourses.isItemChecked(i)) {
                String courseName = (String) listViewCourses.getItemAtPosition(i);
                // Resolve accurate course ID by name + faculty
                Student student = dbHelper.getAllStudents().stream()
                        .filter(s -> s.getStudentId() == studentId)
                        .findFirst()
                        .orElse(null);
                if (student == null) continue;
                Integer courseId = dbHelper.getCourseIdByNameAndFaculty(courseName, student.getFacultyId());
                if (courseId != null) {
                    dbHelper.addEnrollment(studentId, courseId, 1); // replace 1 with actual logged-in user ID
                }
            }
        }
        Toast.makeText(this, "Enrollment saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
