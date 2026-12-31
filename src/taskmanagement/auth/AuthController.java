package taskmanagement.auth;

import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import taskmanagement.auth.dto.LoginRequest;
import taskmanagement.auth.dto.RefreshRequest;
import taskmanagement.auth.dto.RegisterRequest;
import taskmanagement.security.jwt.JwtUtil;
import taskmanagement.token.TokenType;
import taskmanagement.token.dto.Tokens;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public void register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req.email(), req.password());
    }

    @PostMapping("/login")
    public Tokens login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req.email(), req.password());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestAttribute("jwtClaims") Claims claims, @Valid @RequestBody RefreshRequest refreshRequest) {
        Claims refreshTokenClaims = jwtUtil.extractClaims(refreshRequest.refreshToken(), TokenType.REFRESH);
        authService.logout(claims, refreshTokenClaims);
    }

    @PostMapping("/refresh")
    public Tokens refresh(@Valid @RequestBody RefreshRequest refreshRequest) {
        return authService.refresh(refreshRequest.refreshToken());
    }
}
