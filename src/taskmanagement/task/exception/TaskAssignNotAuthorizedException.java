package taskmanagement.task.exception;

public class TaskAssignNotAuthorizedException extends RuntimeException {
    public TaskAssignNotAuthorizedException(String message) {
        super(message);
    }
}
