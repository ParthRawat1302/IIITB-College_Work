package edu.academicerp.faculty.service;

import edu.academicerp.faculty.dto.FacultyResponse;

public record UpdateOutcome(FacultyResponse response, String oldPhotographPath) { }
