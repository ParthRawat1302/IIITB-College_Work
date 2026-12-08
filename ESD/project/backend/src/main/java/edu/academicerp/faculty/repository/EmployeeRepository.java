package edu.academicerp.faculty.repository;

import edu.academicerp.faculty.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    Optional<Employee> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndEmployeeIdNot(String email, String employeeId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            UPDATE employees
               SET employee_id = :newId, first_name = :firstName, last_name = :lastName,
                   email = :email, title = :title, photograph_path = :photoPath, version = version + 1
             WHERE employee_id = :oldId AND version = :version
            """, nativeQuery = true)
    int updateFaculty(@Param("oldId") String oldId, @Param("newId") String newId,
                      @Param("firstName") String firstName, @Param("lastName") String lastName,
                      @Param("email") String email, @Param("title") String title,
                      @Param("photoPath") String photoPath, @Param("version") long version);
}
