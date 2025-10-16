package com.example.studentmanagerapp.model;

public class Student {
    private int studentId;
    private String name;
    private String gender;
    private int facultyId;
    private String facultyName; // for joined query
    private int createdBy;

    public Student() {}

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

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(int facultyId) {
        this.facultyId = facultyId;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public String toString() {
        String facultyLabel = (facultyName != null && !facultyName.isEmpty()) ? (" (" + facultyName + ")") : "";
        return name + facultyLabel;
    }
}
