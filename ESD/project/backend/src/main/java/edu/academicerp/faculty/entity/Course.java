package edu.academicerp.faculty.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @Column(name = "course_id")
    private Long courseId;
    @Column(name = "course_code", nullable = false, unique = true, length = 30)
    private String courseCode;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "faculty", length = 40)
    private String faculty;
    @Column(nullable = false)
    private boolean active = true;
    public Long getCourseId() { return courseId; }
    public String getCourseCode() { return courseCode; }
    public String getName() { return name; }
    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }
    public boolean isActive() { return active; }
}
