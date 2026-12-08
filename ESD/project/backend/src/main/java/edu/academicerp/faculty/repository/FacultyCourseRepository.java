package edu.academicerp.faculty.repository;

import edu.academicerp.faculty.entity.FacultyCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface FacultyCourseRepository extends JpaRepository<FacultyCourse, Long> {
    List<FacultyCourse> findByFaculty(String faculty);
    @Modifying(flushAutomatically = true)
    @Query("delete from FacultyCourse item where item.courseId in :courseIds and item.faculty <> :faculty")
    void deleteOtherFacultyAssignments(@Param("courseIds") Collection<Long> courseIds, @Param("faculty") String faculty);
}
