package com.example.studentmanagerapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_manager.db";
    private static final int DATABASE_VERSION = 2; // increment version

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            // USERS TABLE (matches UserDAO)
            db.execSQL("CREATE TABLE users (" +
                    "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT NOT NULL, " +
                    "fullname TEXT, " +
                    "email TEXT NOT NULL, " +
                    "phone TEXT, " +
                    "password TEXT NOT NULL, " +
                    "gender TEXT, " +
                    "hobbies TEXT, " +
                    "faculty TEXT)");

            // FACULTIES TABLE
            db.execSQL("CREATE TABLE faculties (" +
                    "faculty_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "faculty_name TEXT NOT NULL, " +
                    "dean_name TEXT, " +
                    "created_by INTEGER NOT NULL, " +
                    "FOREIGN KEY(created_by) REFERENCES users(user_id))");

            // STUDENTS TABLE
            db.execSQL("CREATE TABLE students (" +
                    "student_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "gender TEXT, " +
                    "faculty_id INTEGER, " +
                    "created_by INTEGER NOT NULL, " +
                    "FOREIGN KEY(faculty_id) REFERENCES faculties(faculty_id), " +
                    "FOREIGN KEY(created_by) REFERENCES users(user_id))");

            // COURSES TABLE
            db.execSQL("CREATE TABLE courses (" +
                    "course_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "course_name TEXT NOT NULL, " +
                    "faculty_id INTEGER, " +
                    "created_by INTEGER NOT NULL, " +
                    "FOREIGN KEY(faculty_id) REFERENCES faculties(faculty_id), " +
                    "FOREIGN KEY(created_by) REFERENCES users(user_id))");

            // ENROLLMENTS TABLE
            db.execSQL("CREATE TABLE enrollments (" +
                    "enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "student_id INTEGER NOT NULL, " +
                    "course_id INTEGER NOT NULL, " +
                    "created_by INTEGER NOT NULL, " +
                    "FOREIGN KEY(student_id) REFERENCES students(student_id), " +
                    "FOREIGN KEY(course_id) REFERENCES courses(course_id), " +
                    "FOREIGN KEY(created_by) REFERENCES users(user_id))");

            Log.d("DBHelper", "Database created successfully");

        } catch (Exception e) {
            Log.e("DBHelper", "Error creating database: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS enrollments");
        db.execSQL("DROP TABLE IF EXISTS courses");
        db.execSQL("DROP TABLE IF EXISTS students");
        db.execSQL("DROP TABLE IF EXISTS faculties");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
