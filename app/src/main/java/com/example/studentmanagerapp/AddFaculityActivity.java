package com.example.studentmanagerapp;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddFaculityActivity extends AppCompatActivity {

    private EditText etFacultyName, etDeanName;
    private Button btnSave;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_faculity);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Faculty");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etFacultyName = findViewById(R.id.etFacultyName);
        etDeanName = findViewById(R.id.etDeanName);
        btnSave = findViewById(R.id.btnSaveFaculty);
        dbHelper = new DBHelper(this);

        btnSave.setOnClickListener(v -> saveFaculty());
    }

    private void saveFaculty() {
        String facultyName = etFacultyName.getText().toString().trim();
        String deanName = etDeanName.getText().toString().trim();

        if (facultyName.isEmpty()) {
            Toast.makeText(this, "Please enter faculty name", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("faculty_name", facultyName);
        values.put("dean_name", deanName);
        values.put("created_by", 1); // Demo user_id (replace with logged-in user later)

        long result = db.insert("faculties", null, values);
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
