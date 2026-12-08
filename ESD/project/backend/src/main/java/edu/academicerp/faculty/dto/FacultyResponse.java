package edu.academicerp.faculty.dto;
import java.util.List;
public record FacultyResponse(String employeeId, String firstName, String lastName, String email, String title,
                              String photographPath, long version, List<Long> courseIds) { }
