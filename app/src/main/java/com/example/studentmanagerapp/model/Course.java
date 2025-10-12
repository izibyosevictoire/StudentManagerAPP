package com.example.studentmanagerapp.model;

import java.io.Serializable;

public class Course implements Serializable {

    private int courseId;
    private String courseName;
    private int facultyId;
    private int createdBy;

    public Course(int courseId, String courseName, int facultyId, int createdBy) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.facultyId = facultyId;
        this.createdBy = createdBy;
    }

    // Getters
    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public int getFacultyId() { return facultyId; }
    public int getCreatedBy() { return createdBy; }

    // Setters
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    @Override
    public String toString() {
        return "Course{" +
                "courseId=" + courseId +
                ", courseName='" + courseName + '\'' +
                ", facultyId=" + facultyId +
                ", createdBy=" + createdBy +
                '}';
    }
}
