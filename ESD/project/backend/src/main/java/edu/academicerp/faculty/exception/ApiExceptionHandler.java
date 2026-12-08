package edu.academicerp.faculty.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, "One or more fields are invalid.");
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        detail.setProperty("fieldErrors", errors);
        return detail;
    }
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badRequest(RuntimeException exception) { return problem(HttpStatus.BAD_REQUEST, exception.getMessage()); }
    @ExceptionHandler(UnauthorizedException.class)
    ProblemDetail unauthorized(UnauthorizedException exception) { return problem(HttpStatus.UNAUTHORIZED, exception.getMessage()); }
    @ExceptionHandler(ForbiddenException.class)
    ProblemDetail forbidden(ForbiddenException exception) { return problem(HttpStatus.FORBIDDEN, exception.getMessage()); }
    @ExceptionHandler(NotFoundException.class)
    ProblemDetail missing(NotFoundException exception) { return problem(HttpStatus.NOT_FOUND, exception.getMessage()); }
    @ExceptionHandler(ConflictException.class)
    ProblemDetail conflict(ConflictException exception) { return problem(HttpStatus.CONFLICT, exception.getMessage()); }
    private ProblemDetail problem(HttpStatus status, String message) { return ProblemDetail.forStatusAndDetail(status, message == null ? status.getReasonPhrase() : message); }
}
