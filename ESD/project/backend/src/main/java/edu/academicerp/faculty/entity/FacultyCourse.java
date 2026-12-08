package edu.academicerp.faculty.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "faculty_courses", uniqueConstraints = @UniqueConstraint(name = "uk_faculty_course", columnNames = {"faculty", "course_id"}))
public class FacultyCourse {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 40) private String faculty;
    @Column(name = "course_id", nullable = false) private Long courseId;
    protected FacultyCourse() { }
    public FacultyCourse(String faculty, Long courseId) { this.faculty = faculty; this.courseId = courseId; }
    public Long getId() { return id; }
    public String getFaculty() { return faculty; }
    public Long getCourseId() { return courseId; }
}
