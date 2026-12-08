package edu.academicerp.faculty.dto;
import java.time.DayOfWeek;
import java.time.LocalTime;
public record ScheduleResponse(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, String room) { }
