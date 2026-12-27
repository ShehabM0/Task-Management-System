package taskmanagement.exception;

public class CommentRequestNotAuthorizedException extends RuntimeException {
    public CommentRequestNotAuthorizedException(String message) {
        super(message);
    }
}
