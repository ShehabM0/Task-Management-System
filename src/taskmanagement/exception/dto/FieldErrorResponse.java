package taskmanagement.exception.dto;

import java.time.LocalDateTime;
import java.util.List;

public record FieldErrorResponse (
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        List<FieldError> validationErrors
) {}
