package taskmanagement.auth;

import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import taskmanagement.auth.dto.LoginRequest;
import taskmanagement.auth.dto.LoginResponse;
import taskmanagement.auth.dto.RegisterRequest;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public void register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req.email(), req.password());
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req.email(), req.password());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void login(@RequestAttribute("jwtClaims") Claims claims) {
        authService.logout(claims.getId(), claims.getExpiration().toInstant());
    }
}
