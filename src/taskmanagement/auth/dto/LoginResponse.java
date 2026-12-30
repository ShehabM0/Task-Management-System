package taskmanagement.auth.dto;

public record LoginResponse(
        String token
) {
    public static LoginResponse from(String token) {
        return new LoginResponse(token);
    }
}
