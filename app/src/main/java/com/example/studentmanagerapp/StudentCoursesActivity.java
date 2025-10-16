package com.example.studentmanagerapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Button;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.Course;
import com.example.studentmanagerapp.model.Student;

import java.util.List;

public class StudentCoursesActivity extends AppCompatActivity {

    private ListView listViewCourses;
    private TextView txtStudentName;
    private DBHelper dbHelper;
    private Button btnBackToStudents;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_course);

        listViewCourses = findViewById(R.id.listViewCourses);
        txtStudentName = findViewById(R.id.txtStudentName);
        btnBackToStudents = findViewById(R.id.btnBackToStudents);
        dbHelper = new DBHelper(this);

        studentId = getIntent().getIntExtra("student_id", -1);

        loadStudentCourses();

		btnBackToStudents.setOnClickListener(v -> finish());
    }

    private void loadStudentCourses() {
        Student student = dbHelper.getStudentById(studentId);
        if (student == null) return;

        txtStudentName.setText("Courses for: " + student.getName());

        List<String> courses = dbHelper.getCoursesByStudent(studentId);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                courses);

        listViewCourses.setAdapter(adapter);
    }
}
