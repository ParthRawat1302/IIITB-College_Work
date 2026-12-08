package edu.academicerp.faculty.controller;

import edu.academicerp.faculty.config.AppSecurityProperties;
import edu.academicerp.faculty.dto.*;
import edu.academicerp.faculty.entity.Employee;
import edu.academicerp.faculty.repository.EmployeeRepository;
import edu.academicerp.faculty.security.Caller;
import edu.academicerp.faculty.security.CallerIdentityService;
import edu.academicerp.faculty.service.FacultyService;
import edu.academicerp.faculty.service.PhotoStorageService;
import edu.academicerp.faculty.service.UpdateOutcome;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/api")
public class FacultyController {
    private final FacultyService facultyService;
    private final CallerIdentityService callerIdentityService;
    private final EmployeeRepository employeeRepository;
    private final PhotoStorageService photoStorageService;
    private final AppSecurityProperties securityProperties;
    public FacultyController(FacultyService facultyService, CallerIdentityService callerIdentityService,
                             EmployeeRepository employeeRepository, PhotoStorageService photoStorageService,
                             AppSecurityProperties securityProperties) {
        this.facultyService = facultyService; this.callerIdentityService = callerIdentityService;
        this.employeeRepository = employeeRepository; this.photoStorageService = photoStorageService;
        this.securityProperties = securityProperties;
    }
    @GetMapping("/me")
    public CurrentUserResponse me(Authentication authentication, HttpServletRequest request) {
        Caller caller = caller(authentication, request);
        String employeeId = employeeRepository.findByEmailIgnoreCase(caller.email()).map(Employee::getEmployeeId).orElse(null);
        return new CurrentUserResponse(caller.email(), caller.role().name(), employeeId, true);
    }
    @GetMapping("/faculty")
    public List<FacultyResponse> search(@RequestParam(required = false) String search, Authentication authentication, HttpServletRequest request) {
        return facultyService.searchFaculty(search, caller(authentication, request));
    }
    @GetMapping("/faculty/{employeeId}")
    public FacultyResponse getFaculty(@PathVariable String employeeId, Authentication authentication, HttpServletRequest request) {
        return facultyService.getFaculty(employeeId, caller(authentication, request));
    }
    @GetMapping("/courses/available-for-assignment")
    public List<CourseOptionResponse> courses(@RequestParam String facultyId, Authentication authentication, HttpServletRequest request) {
        return facultyService.courseOptions(facultyId, caller(authentication, request));
    }
    @PostMapping(path = "/faculty/{employeeId}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PhotoUploadResponse uploadPhoto(@PathVariable String employeeId, @RequestPart("file") MultipartFile file,
                                           Authentication authentication, HttpServletRequest request) {
        facultyService.authorizeRecordAccess(employeeId, caller(authentication, request));
        return new PhotoUploadResponse(photoStorageService.store(file));
    }
    @PutMapping("/faculty/{employeeId}")
    public FacultyResponse update(@PathVariable String employeeId, @Valid @RequestBody FacultyUpdateRequest body,
                                  Authentication authentication, HttpServletRequest request) {
        UpdateOutcome outcome = facultyService.updateFaculty(employeeId, body, caller(authentication, request));
        photoStorageService.deleteIfReplaced(outcome.oldPhotographPath(), outcome.response().photographPath());
        return outcome.response();
    }
    @GetMapping("/photos/{storedName:.+}")
    public ResponseEntity<Resource> photo(@PathVariable String storedName) throws IOException {
        Resource resource = photoStorageService.load(storedName);
        String contentType = Files.probeContentType(resource.getFile().toPath());
        MediaType type = MediaType.parseMediaType(contentType == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : contentType);
        return ResponseEntity.ok().contentType(type).body(resource);
    }
    private Caller caller(Authentication authentication, HttpServletRequest request) { return callerIdentityService.resolve(authentication, request); }
}
