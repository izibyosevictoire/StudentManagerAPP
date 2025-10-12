package com.example.studentmanagerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.dao.FacultyDAO;
import com.example.studentmanagerapp.model.Faculty;

import java.util.ArrayList;
import java.util.List;

public class FacultyListActivity extends AppCompatActivity {

    private ListView listViewFaculties;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> facultyList;
    private FacultyDAO facultyDAO;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculity_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Faculties");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        listViewFaculties = findViewById(R.id.listViewFaculties);
        facultyList = new ArrayList<>();
        facultyDAO = new FacultyDAO(new DBHelper(this));

        loadFaculties();

        // Click to view students in that faculty
        listViewFaculties.setOnItemClickListener((parent, view, position, id) -> {
            Faculty selectedFaculty = facultyDAO.getAllFaculties().get(position);
            Intent intent = new Intent(FacultyListActivity.this, UserListActivity.class);
            intent.putExtra("faculty_id", selectedFaculty.getFacultyId());
            intent.putExtra("faculty_name", selectedFaculty.getFacultyName());
            startActivity(intent);
        });

        findViewById(R.id.btnAddFaculty).setOnClickListener(v -> {
            startActivity(new Intent(FacultyListActivity.this, AddFacultyActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFaculties(); // Refresh list after adding new faculty
    }

    private void loadFaculties() {
        facultyList.clear();
        List<Faculty> faculties = facultyDAO.getAllFaculties();
        for (Faculty f : faculties) {
            facultyList.add(f.getFacultyName() + " (Dean: " + f.getDeanName() + ")");
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, facultyList);
        listViewFaculties.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
