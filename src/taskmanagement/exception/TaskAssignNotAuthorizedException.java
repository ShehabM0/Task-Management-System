package taskmanagement.exception;

public class TaskAssignNotAuthorizedException extends RuntimeException {
    public TaskAssignNotAuthorizedException(String message) {
        super(message);
    }
}
