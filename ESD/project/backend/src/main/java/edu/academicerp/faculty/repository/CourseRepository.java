package edu.academicerp.faculty.repository;

import edu.academicerp.faculty.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByActiveTrueOrderByCourseCode();
    List<Course> findByCourseIdIn(Collection<Long> courseIds);
}
