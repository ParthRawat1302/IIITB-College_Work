package edu.academicerp.faculty.dto;
public record CurrentUserResponse(String email, String role, String employeeId, boolean securityEnabled) { }
