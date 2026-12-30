package taskmanagement.auth;

import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import taskmanagement.cache.RedisService;
import taskmanagement.security.jwt.JwtUtil;
import taskmanagement.auth.dto.LoginResponse;
import taskmanagement.token.RevokedTokenService;
import taskmanagement.user.UserService;
import taskmanagement.user.exception.EmailAlreadyExistsException;

import java.time.Instant;
import java.util.Locale;

@Service
public class AuthService {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RevokedTokenService revokedTokenService;
    private final RedisService redisService;

    public AuthService(UserService userService, AuthenticationManager authenticationManager, JwtUtil jwtUtil, RevokedTokenService revokedTokenService, RedisService redisService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.revokedTokenService = revokedTokenService;
        this.redisService = redisService;
    }

    @Transactional
    public void register(String email, String password) {
        email = email.trim().toLowerCase(Locale.ROOT);

        if (userService.findByEmail(email))
            throw new EmailAlreadyExistsException("Email already exists!");

        userService.create(email, password);
    }

    @Transactional
    public LoginResponse login(String email, String password) {
        email = email.trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

        return LoginResponse.from(jwtUtil.generateToken(email));
    }

    @Transactional
    public void logout(String tokenId, Instant expiresAt) {
        revokedTokenService.revoke(tokenId, expiresAt);
        redisService.revokeToken(tokenId, expiresAt);

        SecurityContextHolder.clearContext();
    }
}
