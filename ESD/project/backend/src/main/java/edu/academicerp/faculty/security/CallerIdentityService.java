package edu.academicerp.faculty.security;

import edu.academicerp.faculty.config.AppSecurityProperties;
import edu.academicerp.faculty.entity.Employee;
import edu.academicerp.faculty.exception.ForbiddenException;
import edu.academicerp.faculty.exception.UnauthorizedException;
import edu.academicerp.faculty.repository.EmployeeRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;

@Service
public class CallerIdentityService {
    private final AppSecurityProperties properties;
    private final EmployeeRepository employeeRepository;

    public CallerIdentityService(AppSecurityProperties properties, EmployeeRepository employeeRepository) {
        this.properties = properties;
        this.employeeRepository = employeeRepository;
    }

    public Caller resolve(Authentication authentication, HttpServletRequest request) {
        if (!(authentication != null && authentication.getPrincipal() instanceof OAuth2User user)) {
            throw new UnauthorizedException("Google sign-in is required.");
        }
        String email = user.getAttribute("email");
        if (email == null || email.isBlank()) {
            throw new UnauthorizedException("The Google account did not provide a verified email address.");
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        Employee employee = employeeRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ForbiddenException("No employee record is linked to this Google email address."));
        Caller.Role role = "ADMIN".equalsIgnoreCase(employee.getTitle().trim())
                ? Caller.Role.ADMIN : Caller.Role.NORMAL_USER;
        return new Caller(normalizedEmail, role);
    }
}
