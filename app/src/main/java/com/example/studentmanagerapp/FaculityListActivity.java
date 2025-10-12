package com.example.studentmanagerapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class FaculityListActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ListView listViewFaculties;
    private Button btnAddFaculty;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> facultyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculity_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Faculties");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DBHelper(this);
        listViewFaculties = findViewById(R.id.listViewFaculties);
        btnAddFaculty = findViewById(R.id.btnAddFaculty);
        facultyList = new ArrayList<>();

        loadFaculties();

        btnAddFaculty.setOnClickListener(v -> {
            startActivity(new Intent(FaculityListActivity.this, AddFaculityActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFaculties(); // Refresh list after adding new faculty
    }

    private void loadFaculties() {
        facultyList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT faculty_name, dean_name FROM faculties", null);

        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            String dean = cursor.getString(1);
            facultyList.add(name + " (Dean: " + dean + ")");
        }

        cursor.close();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, facultyList);
        listViewFaculties.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
