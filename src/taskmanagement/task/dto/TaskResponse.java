package taskmanagement.task.dto;

import taskmanagement.task.Task;

import java.util.Locale;

public record TaskResponse(
        String id,
        String title,
        String description,
        String status,
        String author
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId().toString(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getAuthor().getEmail().toLowerCase(Locale.ROOT)
        );
    }
}
