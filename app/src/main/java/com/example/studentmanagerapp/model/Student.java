package com.example.studentmanagerapp.model;

import java.io.Serializable;

public class Student implements Serializable {
    private int studentId;
    private String name;
    private String gender;
    private int facultyId;
    private String facultyName; // For easy display
    private int createdBy;

    public Student(int studentId, String name, String gender, int facultyId, String facultyName, int createdBy) {
        this.studentId = studentId;
        this.name = name;
        this.gender = gender;
        this.facultyId = facultyId;
        this.facultyName = facultyName;
        this.createdBy = createdBy;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getGender() {
        return gender;
    }

    public int getFacultyId() {
        return facultyId;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setFacultyId(int facultyId) {
        this.facultyId = facultyId;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }
}
