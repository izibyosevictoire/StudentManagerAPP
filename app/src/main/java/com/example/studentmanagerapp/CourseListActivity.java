package com.example.studentmanagerapp;

import android.content.Intent;
import android.app.AlertDialog;
import android.widget.AdapterView;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Button;
import android.widget.Toast;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class CourseListActivity extends AppCompatActivity {

    private ListView listViewCourses;
    private Button btnAddCourse;
	private Button btnBackToStudents;
    private DBHelper dbHelper;
    private int facultyId;
    private EditText edtSearchCourse;
    private java.util.List<String> allCourses;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        listViewCourses = findViewById(R.id.listViewCourses);
        btnAddCourse = findViewById(R.id.btnAddCourse);
        btnBackToStudents = findViewById(R.id.btnBackToStudents);
        edtSearchCourse = findViewById(R.id.edtSearchCourse);
        dbHelper = new DBHelper(this);

        facultyId = getIntent().getIntExtra("faculty_id", -1);

        if (facultyId != -1) loadCourses(facultyId);
        else Toast.makeText(this, "No faculty selected!", Toast.LENGTH_SHORT).show();

        btnAddCourse.setOnClickListener(v -> {
            Intent intent = new Intent(CourseListActivity.this, AddCourseActivity.class);
            intent.putExtra("faculty_id", facultyId);
            startActivity(intent);
        });


		btnBackToStudents.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (facultyId != -1) loadCourses(facultyId);
    }

    private void loadCourses(int facultyId) {
        List<String> courses = dbHelper.getCourseDisplayByFaculty(facultyId);
        if (courses.isEmpty()) {
            Toast.makeText(this, "No courses found", Toast.LENGTH_SHORT).show();
            return;
        }

        allCourses = new java.util.ArrayList<>(courses);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, allCourses);
        listViewCourses.setAdapter(adapter);

        listViewCourses.setOnItemLongClickListener((parent, view, position, id) -> {
            String selectedCourseName = allCourses.get(position);
            showCourseOptionsDialog(selectedCourseName, facultyId);
            return true;
        });

        edtSearchCourse.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCourses(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void showCourseOptionsDialog(String courseDisplay, int facultyId) {
        String courseName = courseDisplay.split("\n")[0];
        String[] options = new String[]{"Update name", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle(courseName)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        promptUpdateCourseName(courseName, facultyId);
                    } else if (which == 1) {
                        deleteCourseByName(courseName, facultyId);
                    }
                })
                .show();
    }

    private void promptUpdateCourseName(String oldName, int facultyId) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(oldName);
        new AlertDialog.Builder(this)
                .setTitle("Update course name")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        // naive update by name+faculty, acceptable for demo
                        List<String> names = dbHelper.getCoursesByFaculty(facultyId);
                        if (names.contains(oldName)) {
                            // No direct update by name in DBHelper; add a quick helper here by reusing add+delete
                            // Simpler path: delete then add new with same faculty
                            deleteCourseByName(oldName, facultyId);
                            // Use logged-in user as creator of the renamed course
                            android.content.SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                            int creatorId = sp.getInt("logged_in_user_id", -1);
                            dbHelper.addCourse(newName, facultyId, creatorId);
                            loadCourses(facultyId);
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCourseByName(String courseName, int facultyId) {
        // DBHelper lacks delete-by-name; emulate: get all names and delete by raw SQL
        android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("courses", "course_name=? AND faculty_id=?", new String[]{courseName, String.valueOf(facultyId)});
        loadCourses(facultyId);
    }

    private void filterCourses(String query) {
        query = query.toLowerCase();
        java.util.List<String> names = dbHelper.getCourseDisplayByFaculty(facultyId);
        allCourses.clear();
        for (String n : names) {
            if (n.toLowerCase().contains(query)) allCourses.add(n);
        }
        adapter.notifyDataSetChanged();
    }
}
