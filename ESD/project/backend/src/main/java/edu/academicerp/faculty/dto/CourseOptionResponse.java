package edu.academicerp.faculty.dto;
import java.util.List;
public record CourseOptionResponse(Long courseId, String courseCode, String name, String assignedFaculty,
                                   List<ScheduleResponse> schedules) { }
