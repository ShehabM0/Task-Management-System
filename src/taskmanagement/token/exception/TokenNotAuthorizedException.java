package taskmanagement.token.exception;

public class TokenNotAuthorizedException extends RuntimeException {
    public TokenNotAuthorizedException(String message) {
        super(message);
    }
}
