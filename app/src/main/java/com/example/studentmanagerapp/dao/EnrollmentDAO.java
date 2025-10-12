package com.example.studentmanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.studentmanagerapp.DBHelper;
import com.example.studentmanagerapp.model.Enrollment;

import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    private DBHelper dbHelper;

    public EnrollmentDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // Add a new enrollment
    public long addEnrollment(Enrollment enrollment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("student_id", enrollment.getStudentId());
        values.put("course_id", enrollment.getCourseId());
        values.put("created_by", enrollment.getCreatedBy());

        long id = db.insert("enrollments", null, values);
        db.close();
        return id;
    }

    // Get enrollment by ID
    public Enrollment getEnrollmentById(int enrollmentId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("enrollments",
                new String[]{"enrollment_id", "student_id", "course_id", "created_by"},
                "enrollment_id=?",
                new String[]{String.valueOf(enrollmentId)},
                null, null, null);

        Enrollment enrollment = null;
        if (cursor != null && cursor.moveToFirst()) {
            enrollment = new Enrollment(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getInt(2),
                    cursor.getInt(3)
            );
            cursor.close();
        }
        db.close();
        return enrollment;
    }

    // Get all enrollments
    public List<Enrollment> getAllEnrollments() {
        List<Enrollment> enrollments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("enrollments",
                new String[]{"enrollment_id", "student_id", "course_id", "created_by"},
                null, null, null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                enrollments.add(new Enrollment(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getInt(2),
                        cursor.getInt(3)
                ));
            }
            cursor.close();
        }
        db.close();
        return enrollments;
    }

    // Get enrollments by student
    public List<Enrollment> getEnrollmentsByStudent(int studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("enrollments",
                new String[]{"enrollment_id", "student_id", "course_id", "created_by"},
                "student_id=?",
                new String[]{String.valueOf(studentId)},
                null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                enrollments.add(new Enrollment(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getInt(2),
                        cursor.getInt(3)
                ));
            }
            cursor.close();
        }
        db.close();
        return enrollments;
    }

    // Get enrollments by course
    public List<Enrollment> getEnrollmentsByCourse(int courseId) {
        List<Enrollment> enrollments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("enrollments",
                new String[]{"enrollment_id", "student_id", "course_id", "created_by"},
                "course_id=?",
                new String[]{String.valueOf(courseId)},
                null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                enrollments.add(new Enrollment(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getInt(2),
                        cursor.getInt(3)
                ));
            }
            cursor.close();
        }
        db.close();
        return enrollments;
    }

    // Delete an enrollment
    public int deleteEnrollment(int enrollmentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("enrollments", "enrollment_id=?", new String[]{String.valueOf(enrollmentId)});
        db.close();
        return rows;
    }
}
