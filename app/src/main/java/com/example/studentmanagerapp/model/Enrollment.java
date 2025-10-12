package com.example.studentmanagerapp.model;

import java.io.Serializable;

public class Enrollment implements Serializable {

    private int enrollmentId;
    private int studentId;
    private int courseId;
    private int createdBy;

    public Enrollment(int enrollmentId, int studentId, int courseId, int createdBy) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.createdBy = createdBy;
    }

    // Getters
    public int getEnrollmentId() { return enrollmentId; }
    public int getStudentId() { return studentId; }
    public int getCourseId() { return courseId; }
    public int getCreatedBy() { return createdBy; }

    // Setters
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    @Override
    public String toString() {
        return "Enrollment{" +
                "enrollmentId=" + enrollmentId +
                ", studentId=" + studentId +
                ", courseId=" + courseId +
                ", createdBy=" + createdBy +
                '}';
    }
}
