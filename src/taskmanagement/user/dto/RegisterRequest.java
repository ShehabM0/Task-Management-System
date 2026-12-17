package taskmanagement.user.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank
        @Email
        String email,
        @NotBlank
        @Size(min = 6)
        String password
) {}
