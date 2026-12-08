package edu.academicerp.faculty.service;

import edu.academicerp.faculty.dto.*;
import edu.academicerp.faculty.entity.Course;
import edu.academicerp.faculty.entity.CourseSchedule;
import edu.academicerp.faculty.entity.Employee;
import edu.academicerp.faculty.entity.FacultyCourse;
import edu.academicerp.faculty.exception.ConflictException;
import edu.academicerp.faculty.exception.ForbiddenException;
import edu.academicerp.faculty.exception.NotFoundException;
import edu.academicerp.faculty.repository.CourseRepository;
import edu.academicerp.faculty.repository.CourseScheduleRepository;
import edu.academicerp.faculty.repository.EmployeeRepository;
import edu.academicerp.faculty.repository.FacultyCourseRepository;
import edu.academicerp.faculty.security.Caller;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FacultyService {
    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final CourseScheduleRepository scheduleRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final PhotoStorageService photoStorageService;

    public FacultyService(EmployeeRepository employeeRepository, CourseRepository courseRepository,
                          CourseScheduleRepository scheduleRepository, FacultyCourseRepository facultyCourseRepository,
                          PhotoStorageService photoStorageService) {
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.scheduleRepository = scheduleRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.photoStorageService = photoStorageService;
    }

    @Transactional(readOnly = true)
    public FacultyResponse getFaculty(String employeeId, Caller caller) {
        authorizeRecordAccess(employeeId, caller);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Faculty member was not found."));
        return toResponse(employee, assignedCourseIds(employeeId));
    }

    @Transactional(readOnly = true)
    public List<FacultyResponse> searchFaculty(String search, Caller caller) {
        if (!caller.isAdmin()) throw new ForbiddenException("Only an Admin can list faculty records.");
        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return employeeRepository.findAll().stream()
                .filter(employee -> query.isBlank()
                        || employee.getEmployeeId().toLowerCase(Locale.ROOT).contains(query)
                        || employee.getFirstName().toLowerCase(Locale.ROOT).contains(query)
                        || employee.getLastName().toLowerCase(Locale.ROOT).contains(query)
                        || employee.getEmail().toLowerCase(Locale.ROOT).contains(query))
                .sorted(Comparator.comparing(Employee::getEmployeeId))
                .map(employee -> toResponse(employee, assignedCourseIds(employee.getEmployeeId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseOptionResponse> courseOptions(String employeeId, Caller caller) {
        authorizeRecordAccess(employeeId, caller);
        Map<Long, List<ScheduleResponse>> schedules = scheduleRepository.findAll().stream()
                .collect(Collectors.groupingBy(CourseSchedule::getCourseId,
                        Collectors.mapping(item -> new ScheduleResponse(item.getDayOfWeek(), item.getStartTime(), item.getEndTime(), item.getRoom()), Collectors.toList())));
        return courseRepository.findByActiveTrueOrderByCourseCode().stream()
                .map(course -> new CourseOptionResponse(course.getCourseId(), course.getCourseCode(), course.getName(),
                        course.getFaculty(), schedules.getOrDefault(course.getCourseId(), List.of())))
                .toList();
    }

    @Transactional
    public UpdateOutcome updateFaculty(String existingEmployeeId, FacultyUpdateRequest request, Caller caller) {
        authorizeRecordAccess(existingEmployeeId, caller);
        Employee existing = employeeRepository.findById(existingEmployeeId)
                .orElseThrow(() -> new NotFoundException("Faculty member was not found."));
        List<Long> currentIds = assignedCourseIds(existingEmployeeId);
        List<Long> requestedIds = normalizeCourseIds(request.courseIds());

        if (!caller.isAdmin() && !new HashSet<>(currentIds).equals(new HashSet<>(requestedIds))) {
            throw new ForbiddenException("Faculty users cannot add, remove, or change assigned courses.");
        }
        if (!caller.isAdmin() && !existingEmployeeId.equals(request.employeeId().trim())) {
            throw new ForbiddenException("Only an Admin can change an employee ID.");
        }
        if (!caller.isAdmin() && !existing.getTitle().equalsIgnoreCase(request.title().trim())) {
            throw new ForbiddenException("Only an Admin can change an employee title or access role.");
        }
        validateEmployeeChange(existingEmployeeId, existing, request);
        validatePhotoPath(request.photographPath());
        List<Course> selectedCourses = validateCourses(requestedIds);
        validateScheduleConflicts(requestedIds, selectedCourses);

        int updated = employeeRepository.updateFaculty(existingEmployeeId, request.employeeId().trim(),
                request.firstName().trim(), request.lastName().trim(), request.email().trim().toLowerCase(Locale.ROOT),
                request.title().trim(), blankToNull(request.photographPath()), request.version());
        if (updated == 0) {
            throw new ConflictException("This record was changed by another user. Reload it before saving again.");
        }

        String updatedEmployeeId = request.employeeId().trim();
        if (caller.isAdmin()) synchronizeAssignments(updatedEmployeeId, currentIds, requestedIds, selectedCourses);

        Employee refreshed = employeeRepository.findById(updatedEmployeeId)
                .orElseThrow(() -> new NotFoundException("Updated faculty member was not found."));
        return new UpdateOutcome(toResponse(refreshed, assignedCourseIds(updatedEmployeeId)), existing.getPhotographPath());
    }

    public void authorizeRecordAccess(String employeeId, Caller caller) {
        if (caller.isAdmin()) return;
        Employee ownRecord = employeeRepository.findByEmailIgnoreCase(caller.email())
                .orElseThrow(() -> new ForbiddenException("Your Google account is not linked to a faculty record."));
        if (!ownRecord.getEmployeeId().equals(employeeId)) {
            throw new ForbiddenException("You may modify only your own faculty record.");
        }
    }

    private void validateEmployeeChange(String oldId, Employee existing, FacultyUpdateRequest request) {
        String requestedId = request.employeeId().trim();
        if (!requestedId.equals(oldId) && employeeRepository.existsById(requestedId)) {
            throw new ConflictException("Employee ID is already in use.");
        }
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (employeeRepository.existsByEmailIgnoreCaseAndEmployeeIdNot(normalizedEmail, oldId)) {
            throw new ConflictException("Email address is already in use.");
        }
        if (request.version() != existing.getVersion()) {
            throw new ConflictException("This record was changed by another user. Reload it before saving again.");
        }
    }

    private void validatePhotoPath(String path) {
        if (path != null && !path.isBlank() && !photoStorageService.isManagedPath(path)) {
            throw new IllegalArgumentException("The photograph path is invalid.");
        }
    }

    private List<Course> validateCourses(List<Long> requestedIds) {
        List<Course> courses = courseRepository.findByCourseIdIn(requestedIds);
        if (courses.size() != requestedIds.size()) throw new NotFoundException("One or more selected courses do not exist.");
        if (courses.stream().anyMatch(course -> !course.isActive())) throw new ConflictException("An inactive course cannot be assigned.");
        return courses;
    }

    private void validateScheduleConflicts(List<Long> courseIds, List<Course> selectedCourses) {
        List<CourseSchedule> schedules = scheduleRepository.findByCourseIdIn(courseIds);
        Map<Long, Course> coursesById = selectedCourses.stream()
                .collect(Collectors.toMap(Course::getCourseId, course -> course));
        for (int i = 0; i < schedules.size(); i++) {
            for (int j = i + 1; j < schedules.size(); j++) {
                CourseSchedule left = schedules.get(i);
                CourseSchedule right = schedules.get(j);
                if (!left.getCourseId().equals(right.getCourseId()) && left.getDayOfWeek() == right.getDayOfWeek()
                        && left.getStartTime().isBefore(right.getEndTime()) && right.getStartTime().isBefore(left.getEndTime())) {
                    throw new ConflictException("Timetable conflict: " + courseAndTime(coursesById.get(left.getCourseId()), left)
                            + " conflicts with " + courseAndTime(coursesById.get(right.getCourseId()), right) + ".");
                }
            }
        }
    }

    private String courseAndTime(Course course, CourseSchedule schedule) {
        String courseName = course == null ? "Course " + schedule.getCourseId()
                : course.getCourseCode() + " - " + course.getName();
        return courseName + " (" + schedule.getDayOfWeek() + " " + schedule.getStartTime() + "-" + schedule.getEndTime() + ")";
    }

    private void synchronizeAssignments(String employeeId, List<Long> currentIds, List<Long> requestedIds, List<Course> selectedCourses) {
        // An Admin may explicitly reassign a course. Remove its previous mapping before inserting the new one,
        // because the existing UML table allows one primary faculty member per course.
        if (!requestedIds.isEmpty()) {
            facultyCourseRepository.deleteOtherFacultyAssignments(requestedIds, employeeId);
        }
        Set<Long> requested = new HashSet<>(requestedIds);
        List<FacultyCourse> existingAssignments = facultyCourseRepository.findByFaculty(employeeId);
        List<FacultyCourse> removed = existingAssignments.stream().filter(item -> !requested.contains(item.getCourseId())).toList();
        if (!removed.isEmpty()) {
            facultyCourseRepository.deleteAll(removed);
            for (Course course : courseRepository.findByCourseIdIn(removed.stream().map(FacultyCourse::getCourseId).toList())) {
                if (employeeId.equals(course.getFaculty())) course.setFaculty(null);
            }
        }
        Set<Long> current = new HashSet<>(currentIds);
        for (Long courseId : requestedIds) {
            if (!current.contains(courseId)) facultyCourseRepository.save(new FacultyCourse(employeeId, courseId));
        }
        selectedCourses.forEach(course -> course.setFaculty(employeeId));
        courseRepository.saveAll(selectedCourses);
    }

    private List<Long> assignedCourseIds(String employeeId) {
        return facultyCourseRepository.findByFaculty(employeeId).stream().map(FacultyCourse::getCourseId).sorted().toList();
    }

    private List<Long> normalizeCourseIds(List<Long> courseIds) {
        if (courseIds == null) return List.of();
        List<Long> normalized = courseIds.stream().filter(Objects::nonNull).distinct().toList();
        if (normalized.size() != courseIds.size()) throw new IllegalArgumentException("A course may be selected only once.");
        return normalized;
    }

    private FacultyResponse toResponse(Employee employee, List<Long> courseIds) {
        return new FacultyResponse(employee.getEmployeeId(), employee.getFirstName(), employee.getLastName(), employee.getEmail(),
                employee.getTitle(), employee.getPhotographPath(), employee.getVersion(), courseIds);
    }

    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value; }

}
