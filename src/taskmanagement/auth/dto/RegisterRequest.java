package taskmanagement.auth.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank
        @Email(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        String email,
        @NotBlank
        @Size(min = 6)
        String password
) {}
