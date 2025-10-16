package com.example.studentmanagerapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.DBHelper;
import com.example.studentmanagerapp.R;
import com.example.studentmanagerapp.model.User;

public class AddFacultyActivity extends AppCompatActivity {

    private EditText edtFacultyName, edtDeanName;
    private Button btnSaveFaculty, btnViewFaculties, btnBackToStudents;
    private DBHelper dbHelper;
    private int loggedInUserId; // from logged-in user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_faculity);

        dbHelper = new DBHelper(this);

        edtFacultyName = findViewById(R.id.etFacultyName);
        edtDeanName = findViewById(R.id.etDeanName);
        btnSaveFaculty = findViewById(R.id.btnSaveFaculty);
        btnViewFaculties = findViewById(R.id.btnViewFaculties);
        btnBackToStudents = findViewById(R.id.btnBackToStudents);

        // Get logged-in user ID (passed from Login or Dashboard)
        loggedInUserId = getIntent().getIntExtra("user_id", -1);

        btnSaveFaculty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String facultyName = edtFacultyName.getText().toString().trim();
                String deanName = edtDeanName.getText().toString().trim();

                if (facultyName.isEmpty()) {
                    Toast.makeText(AddFacultyActivity.this, "Faculty name is required", Toast.LENGTH_SHORT).show();
                    return;
                }

                long result = dbHelper.addFaculty(facultyName, deanName, loggedInUserId);

                if (result != -1) {
                    Toast.makeText(AddFacultyActivity.this, "Faculty added successfully", Toast.LENGTH_SHORT).show();
                    edtFacultyName.setText("");
                    edtDeanName.setText("");
                } else {
                    Toast.makeText(AddFacultyActivity.this, "Error adding faculty", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnViewFaculties.setOnClickListener(v -> {
            Intent intent = new Intent(AddFacultyActivity.this, FacultyListActivity.class);
            startActivity(intent);
        });

        btnBackToStudents.setOnClickListener(v -> {
			finish();
        });
    }
}