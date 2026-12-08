package edu.academicerp.faculty.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record FacultyUpdateRequest(
        @NotBlank @Size(max = 40) String employeeId,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 100) String title,
        @Size(max = 512) String photographPath,
        @NotNull Long version,
        @NotNull List<@NotNull Long> courseIds
) { }
