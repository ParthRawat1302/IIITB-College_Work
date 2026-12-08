package edu.academicerp.faculty.security;

public record Caller(String email, Role role) {
    public enum Role { ADMIN, NORMAL_USER }
    public boolean isAdmin() { return role == Role.ADMIN; }
}
