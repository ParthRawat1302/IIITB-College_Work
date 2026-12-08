package edu.academicerp.faculty.repository;

import edu.academicerp.faculty.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {
    List<CourseSchedule> findByCourseIdIn(Collection<Long> courseIds);
}
