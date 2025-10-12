package com.example.studentmanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.studentmanagerapp.DBHelper;
import com.example.studentmanagerapp.model.Course;

import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    private DBHelper dbHelper;

    public CourseDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // Add a new course
    public long addCourse(Course course) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("course_name", course.getCourseName());
        values.put("faculty_id", course.getFacultyId());
        values.put("created_by", course.getCreatedBy());

        long id = db.insert("courses", null, values);
        db.close();
        return id;
    }

    // Get a course by ID
    public Course getCourseById(int courseId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("courses",
                new String[]{"course_id", "course_name", "faculty_id", "created_by"},
                "course_id=?",
                new String[]{String.valueOf(courseId)},
                null, null, null);

        Course course = null;
        if (cursor != null && cursor.moveToFirst()) {
            course = new Course(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getInt(3)
            );
            cursor.close();
        }
        db.close();
        return course;
    }

    // Get all courses
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("courses",
                new String[]{"course_id", "course_name", "faculty_id", "created_by"},
                null, null, null, null, "course_name ASC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                courses.add(new Course(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getInt(3)
                ));
            }
            cursor.close();
        }
        db.close();
        return courses;
    }

    // Get courses by faculty
    public List<Course> getCoursesByFaculty(int facultyId) {
        List<Course> courses = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("courses",
                new String[]{"course_id", "course_name", "faculty_id", "created_by"},
                "faculty_id=?",
                new String[]{String.valueOf(facultyId)},
                null, null, "course_name ASC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                courses.add(new Course(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getInt(3)
                ));
            }
            cursor.close();
        }
        db.close();
        return courses;
    }

    // Update a course
    public int updateCourse(Course course) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("course_name", course.getCourseName());
        values.put("faculty_id", course.getFacultyId());
        values.put("created_by", course.getCreatedBy());

        int rows = db.update("courses", values, "course_id=?",
                new String[]{String.valueOf(course.getCourseId())});
        db.close();
        return rows;
    }

    // Delete a course
    public int deleteCourse(int courseId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("courses", "course_id=?", new String[]{String.valueOf(courseId)});
        db.close();
        return rows;
    }
}
