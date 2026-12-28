package taskmanagement.task.exception;

public class TaskAccessNotAuthorizedException extends RuntimeException {
    public TaskAccessNotAuthorizedException(String message) {
        super(message);
    }
}
