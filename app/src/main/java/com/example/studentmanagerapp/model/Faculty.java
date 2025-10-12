package com.example.studentmanagerapp.model;

public class Faculty {
    private int facultyId;
    private String facultyName;
    private String deanName;
    private int createdBy;

    public Faculty(int facultyId, String facultyName, String deanName, int createdBy) {
        this.facultyId = facultyId;
        this.facultyName = facultyName;
        this.deanName = deanName;
        this.createdBy = createdBy;
    }

    public int getFacultyId() { return facultyId; }
    public String getFacultyName() { return facultyName; }
    public String getDeanName() { return deanName; }
    public int getCreatedBy() { return createdBy; }
}
