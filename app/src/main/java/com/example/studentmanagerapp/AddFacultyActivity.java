package com.example.studentmanagerapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.dao.FacultyDAO;

public class AddFacultyActivity extends AppCompatActivity {

    private EditText etFacultyName, etDeanName;
    private Button btnSave;
    private FacultyDAO facultyDAO;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_faculity);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Faculty");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        etFacultyName = findViewById(R.id.etFacultyName);
        etDeanName = findViewById(R.id.etDeanName);
        btnSave = findViewById(R.id.btnSaveFaculty);
        facultyDAO = new FacultyDAO(new DBHelper(this));

        btnSave.setOnClickListener(v -> saveFaculty());
    }

    private void saveFaculty() {
        String facultyName = etFacultyName.getText().toString().trim();
        String deanName = etDeanName.getText().toString().trim();

        if (facultyName.isEmpty()) {
            Toast.makeText(this, "Please enter faculty name", Toast.LENGTH_SHORT).show();
            return;
        }

        int loggedInUserId = sharedPreferences.getInt("logged_in_user_id", 1);

        long result = facultyDAO.insertFaculty(facultyName, deanName, loggedInUserId);
        if (result != -1) {
            Toast.makeText(this, "Faculty added successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add faculty", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
