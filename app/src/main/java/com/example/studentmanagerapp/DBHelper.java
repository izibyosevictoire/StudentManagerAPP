package com.example.studentmanagerapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.studentmanagerapp.model.Faculty;
import com.example.studentmanagerapp.model.Student;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_manager.db";
    private static final int DATABASE_VERSION = 3; // increment when structure changes

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            // USERS TABLE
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

            // ENROLLMENTS TABLE (bonus many-to-many)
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

    // -----------------------------
    // FACULTY CRUD OPERATIONS
    // -----------------------------

    public long addFaculty(String facultyName, String deanName, int createdBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("faculty_name", facultyName);
        values.put("dean_name", deanName);
        values.put("created_by", createdBy);
        return db.insert("faculties", null, values);
    }

    public List<Faculty> getAllFaculties() {
        List<Faculty> faculties = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT faculty_id, faculty_name, dean_name, created_by FROM faculties", null);

        if (cursor.moveToFirst()) {
            do {
                Faculty faculty = new Faculty();
                faculty.setFacultyId(cursor.getInt(0));
                faculty.setFacultyName(cursor.getString(1));
                faculty.setDeanName(cursor.getString(2));
                faculty.setCreatedBy(cursor.getInt(3));
                faculties.add(faculty);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return faculties;
    }

    public int updateFaculty(int facultyId, String facultyName, String deanName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("faculty_name", facultyName);
        values.put("dean_name", deanName);
        return db.update("faculties", values, "faculty_id=?", new String[]{String.valueOf(facultyId)});
    }

    public int deleteFaculty(int facultyId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("faculties", "faculty_id=?", new String[]{String.valueOf(facultyId)});
    }

    // -----------------------------
    // STUDENT CRUD + JOIN
    // -----------------------------

    public long addStudent(String name, String gender, int facultyId, int createdBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("gender", gender);
        values.put("faculty_id", facultyId);
        values.put("created_by", createdBy);
        return db.insert("students", null, values);
    }
    public List<String> getAllCourses() {
        List<String> courses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT course_name FROM courses", null);
        if (cursor.moveToFirst()) {
            do {
                courses.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return courses;
    }
    public List<Student> getStudentsByFaculty(int facultyId) {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT s.student_id, s.name, s.gender, s.faculty_id, f.faculty_name " +
                "FROM students s LEFT JOIN faculties f ON s.faculty_id = f.faculty_id " +
                "WHERE s.faculty_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(facultyId)});

        if (cursor.moveToFirst()) {
            do {
                Student student = new Student();
                student.setStudentId(cursor.getInt(0));
                student.setName(cursor.getString(1));
                student.setGender(cursor.getString(2));
                student.setFacultyId(cursor.getInt(3));
                student.setFacultyName(cursor.getString(4));
                students.add(student);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return students;
    }
    public Faculty getFacultyById(int facultyId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT faculty_id, faculty_name, dean_name, created_by FROM faculties WHERE faculty_id=?",
                new String[]{String.valueOf(facultyId)});
        if (cursor.moveToFirst()) {
            Faculty faculty = new Faculty();
            faculty.setFacultyId(cursor.getInt(0));
            faculty.setFacultyName(cursor.getString(1));
            faculty.setDeanName(cursor.getString(2));
            faculty.setCreatedBy(cursor.getInt(3));
            cursor.close();
            return faculty;
        }
        cursor.close();
        return null;
    }

    public List<String> getCoursesByStudent(int studentId) {
        List<String> courses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT c.course_name FROM enrollments e " +
                "JOIN courses c ON e.course_id = c.course_id " +
                "WHERE e.student_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(studentId)});
        if (cursor.moveToFirst()) {
            do {
                courses.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return courses;
    }


    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT s.student_id, s.name, s.gender, s.faculty_id, f.faculty_name, s.created_by " +
                "FROM students s LEFT JOIN faculties f ON s.faculty_id = f.faculty_id";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Student student = new Student();
                student.setStudentId(cursor.getInt(0));
                student.setName(cursor.getString(1));
                student.setGender(cursor.getString(2));
                student.setFacultyId(cursor.getInt(3));
                student.setFacultyName(cursor.getString(4));
                student.setCreatedBy(cursor.getInt(5));
                students.add(student);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return students;
    }

    // Export students with created_by and faculty to CSV string (includes username)
    public String exportStudentsCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("student_id,name,gender,faculty_id,faculty_name,created_by,created_by_username\n");
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT s.student_id, s.name, s.gender, s.faculty_id, f.faculty_name, s.created_by, u.username " +
                "FROM students s " +
                "LEFT JOIN faculties f ON s.faculty_id = f.faculty_id " +
                "LEFT JOIN users u ON s.created_by = u.user_id";
        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            int sid = cursor.getInt(0);
            String name = csvEscape(cursor.getString(1));
            String gender = csvEscape(cursor.getString(2));
            int fid = cursor.getInt(3);
            String fname = csvEscape(cursor.getString(4));
            int createdBy = cursor.getInt(5);
            String createdByUsername = csvEscape(cursor.getString(6));
            sb.append(sid).append(',')
                    .append(name).append(',')
                    .append(gender).append(',')
                    .append(fid).append(',')
                    .append(fname).append(',')
                    .append(createdBy).append(',')
                    .append(createdByUsername)
                    .append('\n');
        }
        cursor.close();
        return sb.toString();
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        boolean needsQuote = value.contains(",") || value.contains("\n") || value.contains("\"");
        String escaped = value.replace("\"", "\"\"");
        if (needsQuote) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    public int updateStudent(int studentId, String name, String gender, int facultyId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("gender", gender);
        values.put("faculty_id", facultyId);
        return db.update("students", values, "student_id=?", new String[]{String.valueOf(studentId)});
    }

    public int deleteStudent(int studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("students", "student_id=?", new String[]{String.valueOf(studentId)});
    }

    // -----------------------------
    // COURSE + ENROLLMENT (Bonus)
    // -----------------------------

    public long addCourse(String courseName, int facultyId, int createdBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("course_name", courseName);
        values.put("faculty_id", facultyId);
        values.put("created_by", createdBy);
        return db.insert("courses", null, values);
    }

    public List<String> getCoursesByFaculty(int facultyId) {
        List<String> courses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT course_name FROM courses WHERE faculty_id=?",
                new String[]{String.valueOf(facultyId)});
        if (cursor.moveToFirst()) {
            do {
                courses.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return courses;
    }

    // Display helper: Course name with creator username for a faculty
    public List<String> getCourseDisplayByFaculty(int facultyId) {
        List<String> display = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT c.course_name, u.username FROM courses c LEFT JOIN users u ON c.created_by = u.user_id WHERE c.faculty_id=?",
                new String[]{String.valueOf(facultyId)}
        );
        if (cursor.moveToFirst()) {
            do {
                String courseName = cursor.getString(0);
                String username = cursor.getString(1);
                if (username == null) username = "";
                display.add(courseName + "\nCreated by: " + username);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return display;
    }

    // Helper: map course name+faculty to ID (for enrollment UI)
    public Integer getCourseIdByNameAndFaculty(String courseName, int facultyId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT course_id FROM courses WHERE course_name=? AND faculty_id=? LIMIT 1",
                new String[]{courseName, String.valueOf(facultyId)}
        );
        Integer id = null;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }


    public long addEnrollment(int studentId, int courseId, int createdBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("student_id", studentId);
        values.put("course_id", courseId);
        values.put("created_by", createdBy);
        return db.insert("enrollments", null, values);
    }

    // Get courses a student is enrolled in
    public List<String> getEnrolledCoursesByStudent(int studentId) {
        List<String> courses = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT c.course_name FROM enrollments e " +
                        "JOIN courses c ON e.course_id = c.course_id " +
                        "WHERE e.student_id=?",
                new String[]{String.valueOf(studentId)}
        );
        if (cursor.moveToFirst()) {
            do {
                courses.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return courses;
    }

    // Get students in a course
    public List<String> getStudentsByCourse(int courseId) {
        List<String> students = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT s.name FROM enrollments e " +
                        "JOIN students s ON e.student_id = s.student_id " +
                        "WHERE e.course_id=?",
                new String[]{String.valueOf(courseId)}
        );
        if (cursor.moveToFirst()) {
            do {
                students.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return students;
    }
    // Get Student by ID with Faculty info and creator
    public Student getStudentById(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT s.student_id, s.name, s.gender, f.faculty_name, s.created_by " +
                        "FROM students s LEFT JOIN faculties f ON s.faculty_id = f.faculty_id " +
                        "WHERE s.student_id=?",
                new String[]{String.valueOf(studentId)}
        );

        if (cursor.moveToFirst()) {
            Student student = new Student();
            student.setStudentId(cursor.getInt(0));
            student.setName(cursor.getString(1));
            student.setGender(cursor.getString(2));
            student.setFacultyName(cursor.getString(3));
            student.setCreatedBy(cursor.getInt(4));
            cursor.close();
            return student;
        }
        cursor.close();
        return null;
    }



}
