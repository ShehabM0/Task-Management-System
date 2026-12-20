package taskmanagement.exception.dto;

public record FieldError(
        String field,
        String message
) {}