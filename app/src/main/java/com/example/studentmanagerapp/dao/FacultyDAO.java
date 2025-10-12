package com.example.studentmanagerapp.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.studentmanagerapp.DBHelper;
import com.example.studentmanagerapp.model.Faculty;

import java.util.ArrayList;
import java.util.List;

public class FacultyDAO {

    private DBHelper dbHelper;

    public FacultyDAO(DBHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // Insert a new Faculty
    public long insertFaculty(String facultyName, String deanName, int createdBy) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("faculty_name", facultyName);
        values.put("dean_name", deanName);
        values.put("created_by", createdBy);
        return db.insert("faculties", null, values);
    }

    // Get all Faculties
    public List<Faculty> getAllFaculties() {
        List<Faculty> faculties = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT faculty_id, faculty_name, dean_name, created_by FROM faculties", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String dean = cursor.getString(2);
                int createdBy = cursor.getInt(3);

                faculties.add(new Faculty(id, name, dean, createdBy));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return faculties;
    }

    // Get Faculty by ID
    public Faculty getFacultyById(int facultyId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT faculty_id, faculty_name, dean_name, created_by FROM faculties WHERE faculty_id = ?",
                new String[]{String.valueOf(facultyId)}
        );

        Faculty faculty = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            String name = cursor.getString(1);
            String dean = cursor.getString(2);
            int createdBy = cursor.getInt(3);
            faculty = new Faculty(id, name, dean, createdBy);
        }
        cursor.close();
        return faculty;
    }

    // Update a Faculty
    public int updateFaculty(int facultyId, String facultyName, String deanName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("faculty_name", facultyName);
        values.put("dean_name", deanName);
        return db.update("faculties", values, "faculty_id = ?", new String[]{String.valueOf(facultyId)});
    }

    // Delete a Faculty
    public int deleteFaculty(int facultyId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("faculties", "faculty_id = ?", new String[]{String.valueOf(facultyId)});
    }
}
