package com.example.studentmanagerapp.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.studentmanagerapp.DBHelper;
import com.example.studentmanagerapp.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private DBHelper dbHelper;

    public StudentDAO(DBHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // Insert student
    public long insertStudent(String name, String gender, int facultyId, int createdBy) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("gender", gender);
        values.put("faculty_id", facultyId);
        values.put("created_by", createdBy);
        return db.insert("students", null, values);
    }

    // Get all students with faculty names using JOIN
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT s.student_id, s.name, s.gender, s.faculty_id, f.faculty_name, s.created_by " +
                        "FROM students s LEFT JOIN faculties f ON s.faculty_id = f.faculty_id",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int studentId = cursor.getInt(0);
                String name = cursor.getString(1);
                String gender = cursor.getString(2);
                int facultyId = cursor.getInt(3);
                String facultyName = cursor.getString(4);
                int createdBy = cursor.getInt(5);

                students.add(new Student(studentId, name, gender, facultyId, facultyName, createdBy));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return students;
    }

    // Update student
    public int updateStudent(int studentId, String name, String gender, int facultyId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("gender", gender);
        values.put("faculty_id", facultyId);
        return db.update("students", values, "student_id = ?", new String[]{String.valueOf(studentId)});
    }

    // Delete student
    public int deleteStudent(int studentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("students", "student_id = ?", new String[]{String.valueOf(studentId)});
    }
}
