package taskmanagement.task.dto;

import jakarta.validation.constraints.NotNull;
import taskmanagement.task.TaskStatus;

public record TaskUpdateStatusRequest(
        @NotNull
        TaskStatus status
) {}
