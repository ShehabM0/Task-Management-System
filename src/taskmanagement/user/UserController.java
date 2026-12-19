package taskmanagement.user;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import taskmanagement.security.CustomUserDetails;
import taskmanagement.security.JwtUtil;
import taskmanagement.user.dto.RegisterRequest;

import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/api/accounts")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest req) {
        userService.register(req.email(), req.password());
        return ResponseEntity.status(HttpStatus.OK).body("User registered successfully.");
    }

    @PostMapping("/api/auth/token")
    public ResponseEntity<Map<String, String>> login(@AuthenticationPrincipal CustomUserDetails ud) {
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("token", jwtUtil.generateToken(ud.getEmail())));
    }
}
