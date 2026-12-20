package taskmanagement.task.dto;

import taskmanagement.task.TaskStatus;
import taskmanagement.task.Task;

import java.util.Locale;

public record TaskResponse(
        String id,
        String title,
        String description,
        TaskStatus status,
        String author,
        String assignee
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId().toString(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getAuthor().getEmail().toLowerCase(Locale.ROOT),
                task.getAssignee() == null ? "none" : task.getAssignee().getEmail()
        );
    }
}
