package com.example.studentmanagerapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.Faculty;

import java.util.ArrayList;
import java.util.List;

public class AddStudentActivity extends AppCompatActivity {

    private EditText edtStudentName;
    private Spinner spinnerFaculty;
    private Button btnSaveStudent;
    private Button btnAddFacultyFromStudent;
    private Button btnBackToStudents;
    private DBHelper dbHelper;
    private int loggedInUserId; // Passed from login or dashboard

    private List<Faculty> facultyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        edtStudentName = findViewById(R.id.edtStudentName);
        spinnerFaculty = findViewById(R.id.spinnerFaculty);
        btnSaveStudent = findViewById(R.id.btnSaveStudent);
        btnAddFacultyFromStudent = findViewById(R.id.btnAddFacultyFromStudent);
        btnBackToStudents = findViewById(R.id.btnBackToStudents);

        dbHelper = new DBHelper(this);
        loggedInUserId = getIntent().getIntExtra("user_id", -1);

        loadFacultiesIntoSpinner();

        btnSaveStudent.setOnClickListener(v -> saveStudent());
        btnAddFacultyFromStudent.setOnClickListener(v -> {
            Intent i = new Intent(AddStudentActivity.this, AddFacultyActivity.class);
            i.putExtra("user_id", loggedInUserId);
            startActivity(i);
        });

        btnBackToStudents.setOnClickListener(v -> {
            startActivity(new Intent(AddStudentActivity.this, StudentListActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh faculties after returning from AddFaculty
        loadFacultiesIntoSpinner();
    }

    private void loadFacultiesIntoSpinner() {
        facultyList = dbHelper.getAllFaculties();
        List<String> facultyNames = new ArrayList<>();
        for (Faculty f : facultyList) {
            facultyNames.add(f.getFacultyName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, facultyNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFaculty.setAdapter(adapter);
    }

    private void saveStudent() {
        String studentName = edtStudentName.getText().toString().trim();
        if (studentName.isEmpty()) {
            Toast.makeText(this, "Student name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (facultyList.isEmpty()) {
            Toast.makeText(this, "No faculties available. Please add a faculty first.", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = spinnerFaculty.getSelectedItemPosition();
        Faculty selectedFaculty = facultyList.get(selectedPosition);

		long result = dbHelper.addStudent(studentName, "Unknown", selectedFaculty.getFacultyId(), loggedInUserId);

        if (result != -1) {
            Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show();
			// Navigate back to the student list so the user immediately sees the updated list
			startActivity(new Intent(AddStudentActivity.this, StudentListActivity.class));
			finish();
        } else {
            Toast.makeText(this, "Error adding student", Toast.LENGTH_SHORT).show();
        }
    }
}
