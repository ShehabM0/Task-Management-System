package taskmanagement.task.dto;

public record TaskUpdateRequest(
        String title,
        String description) {
}