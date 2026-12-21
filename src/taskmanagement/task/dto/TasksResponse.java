package taskmanagement.task.dto;

import taskmanagement.task.Task;
import taskmanagement.task.TaskStatus;

import java.util.Locale;

public record TasksResponse(
        String id,
        String title,
        String description,
        TaskStatus status,
        String author,
        String assignee,
        int total_comments
) {
    public static TasksResponse from(Task task) {
        return new TasksResponse(
                task.getId().toString(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getAuthor().getEmail().toLowerCase(Locale.ROOT),
                task.getAssignee() == null ? "none" : task.getAssignee().getEmail(),
                task.getTotalComments()
        );
    }
}
