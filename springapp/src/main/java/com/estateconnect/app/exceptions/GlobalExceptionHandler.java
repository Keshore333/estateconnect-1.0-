package com.estateconnect.app.exceptions;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import com.estateconnect.app.model.ErrorLogs;
import com.estateconnect.app.repository.ErrorLogsRepo;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ErrorLogsRepo errorLogsRepo;

    public GlobalExceptionHandler(
            ErrorLogsRepo errorLogsRepo) {

        this.errorLogsRepo = errorLogsRepo;
    }

    private void logError(
            String message,
            String exceptionType,
            WebRequest request) {

        String endpoint = extractEndpoint(request);

        try {
            ErrorLogs errorLog = new ErrorLogs(
                    message,
                    LocalDateTime.now(),
                    exceptionType,
                    endpoint);

            errorLogsRepo.save(errorLog);

            LOGGER.debug(
                    "Exception persisted successfully exceptionType={} endpoint={}",
                    exceptionType,
                    endpoint);

        } catch (Exception exception) {
            LOGGER.error(
                    "Failed to persist exception in error_logs table "
                            + "exceptionType={} endpoint={}",
                    exceptionType,
                    endpoint,
                    exception);
        }
    }

    private String extractEndpoint(WebRequest request) {

        if (request instanceof ServletWebRequest) {
            ServletWebRequest servletWebRequest =
                    (ServletWebRequest) request;

            return servletWebRequest
                    .getRequest()
                    .getRequestURI();
        }

        return "Unknown";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException exception,
            WebRequest request) {

        LOGGER.warn(
                "Resource not found message={}",
                exception.getMessage());

        logError(
                exception.getMessage(),
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                exception.getMessage());
    }

    @ExceptionHandler(DuplicatePropertyException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateProperty(
            DuplicatePropertyException exception,
            WebRequest request) {

        LOGGER.warn(
                "Duplicate property request rejected message={}",
                exception.getMessage());

        logError(
                exception.getMessage(),
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                "Conflict",
                exception.getMessage());
    }

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateUser(
            DuplicateUserException exception,
            WebRequest request) {

        LOGGER.warn(
                "Duplicate user registration request rejected");

        logError(
                exception.getMessage(),
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                "Conflict",
                exception.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(
            InvalidCredentialsException exception,
            WebRequest request) {

        LOGGER.warn(
                "Authentication request rejected because credentials are invalid");

        logError(
                exception.getMessage(),
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                "Invalid email or password");
    }

    @ExceptionHandler({
            PropertyException.class,
            PropertyInquiryException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            RuntimeException exception,
            WebRequest request) {

        LOGGER.warn(
                "Bad request rejected exceptionType={} message={}",
                exception.getClass().getSimpleName(),
                exception.getMessage());

        logError(
                exception.getMessage(),
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException exception,
            WebRequest request) {

        LOGGER.warn(
                "Request validation failed fieldErrorCount={}",
                exception.getBindingResult()
                        .getFieldErrorCount());

        logError(
                "Request validation failed",
                exception.getClass().getSimpleName(),
                request);

        // TreeMap keeps the fields in a stable (alphabetical) order.
        Map<String, String> validationErrors =
                new TreeMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(fieldError ->
                        validationErrors.merge(
                                fieldError.getField(),
                                fieldError.getDefaultMessage(),
                                // Several rules can fail for one field: keep the first.
                                (first, second) -> first));

        Map<String, Object> body = new HashMap<>();
        body.put(
                "timestamp",
                LocalDateTime.now().toString());
        body.put(
                "status",
                HttpStatus.BAD_REQUEST.value());
        body.put(
                "error",
                "Validation Failed");
        // Readable summary for the UI, e.g. "Title is required; Price must be greater than 0".
        body.put(
                "message",
                String.join("; ", validationErrors.values()));
        body.put(
                "messages",
                validationErrors);

        return new ResponseEntity<>(
                body,
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(
            BadCredentialsException exception,
            WebRequest request) {

        LOGGER.warn(
                "Spring Security authentication request rejected");

        logError(
                "Invalid email or password",
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                "Invalid email or password");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            AccessDeniedException exception,
            WebRequest request) {

        LOGGER.warn(
                "Access denied for requested endpoint");

        logError(
                "Access denied",
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.FORBIDDEN,
                "Forbidden",
                "Access denied");
    }
    @ExceptionHandler(InvalidOAuthLoginCodeException.class)
public ResponseEntity<Map<String, Object>>
        handleInvalidOAuthLoginCode(
                InvalidOAuthLoginCodeException exception,
                WebRequest request) {

    LOGGER.warn(
            "OAuth login-code exchange rejected");

    logError(
            exception.getMessage(),
            exception.getClass().getSimpleName(),
            request);

    return buildErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Unauthorized",
            "Google login has expired or is invalid. "
                    + "Please sign in again.");
}

    /**
     * A {@code @Validated} service rejected its input (for example an invalid
     * property passed to PropertyService). Returns 400 with the rule messages.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException exception,
            WebRequest request) {

        String message = exception.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .sorted()
                .collect(Collectors.joining("; "));

        LOGGER.warn("Service validation failed: {}", message);

        logError(
                message,
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                message);
    }

    /**
     * Malformed JSON or a value of the wrong type (for example text in a
     * number field) becomes 400 Bad Request instead of 500.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(
            HttpMessageNotReadableException exception,
            WebRequest request) {

        LOGGER.warn("Unreadable request body: {}", exception.getMostSpecificCause().getMessage());

        logError(
                "Unreadable request body",
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                "Request body is invalid or has a value of the wrong type");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(
            Exception exception,
            WebRequest request) {

        LOGGER.error(
                "Unexpected application exception",
                exception);

        logError(
                exception.getMessage() != null
                        ? exception.getMessage()
                        : "Unexpected application exception",
                exception.getClass().getSimpleName(),
                request);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "An unexpected error occurred");
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            HttpStatus status,
            String error,
            String message) {

        Map<String, Object> body = new HashMap<>();

        body.put(
                "timestamp",
                LocalDateTime.now().toString());
        body.put(
                "status",
                status.value());
        body.put(
                "error",
                error);
        body.put(
                "message",
                message);

        return new ResponseEntity<>(
                body,
                status);
    }
}