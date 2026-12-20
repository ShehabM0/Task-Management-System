package taskmanagement.task.dto;

import jakarta.validation.constraints.Pattern;

public record TaskAssignRequest(
        @Pattern(
                regexp = "(?i)^none$|^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
                message = "Assignee must be a valid email address or 'none'!"
        )
        String assignee
) {}
