package taskmanagement.task;

import org.springframework.stereotype.Component;
import taskmanagement.task.exception.TaskAccessNotAuthorizedException;

@Component("taskAuthorization")
public class TaskAuthorization {
    private final TaskRepository taskRepository;

    public TaskAuthorization(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public boolean isAuthorOrAssignee(Long taskId, Long uid) {
        if(taskRepository.existsByIdAndAuthorIdOrIdAndAssigneeId(taskId, uid, taskId, uid))
            return true;
        throw new TaskAccessNotAuthorizedException("Only the author or assignee allowed to access this task!");
    }

    public boolean isAuthor(Long taskId, Long uid) {
        if(taskRepository.existsByIdAndAuthorId(taskId, uid))
            return true;
        throw new TaskAccessNotAuthorizedException("Only the author allowed to access this task!");
    }
}
