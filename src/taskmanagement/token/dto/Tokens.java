package taskmanagement.token.dto;

public record Tokens(
        String accessToken,
        String refreshToken
) {
    public static Tokens from(String accessToken, String refreshToken) {
        return new Tokens(accessToken, refreshToken);
    }
}
