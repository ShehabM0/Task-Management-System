package taskmanagement.auth;

import io.jsonwebtoken.Claims;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import taskmanagement.cache.RedisService;
import taskmanagement.security.jwt.JwtUtil;
import taskmanagement.token.RevokedTokenService;
import taskmanagement.token.TokenType;
import taskmanagement.token.dto.Tokens;
import taskmanagement.token.exception.RevokedTokenException;
import taskmanagement.token.exception.TokenNotAuthorizedException;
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
    public Tokens login(String email, String password) {
        email = email.trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

        return jwtUtil.generateTokens(email);
    }

    @Transactional
    public void logout(Claims accessTokenClaims, Claims refreshTokenClaims) {
        String accessTokenId = accessTokenClaims.getId();
        Instant accessTokenExpiresAt = accessTokenClaims.getExpiration().toInstant();

        String refreshTokenId = refreshTokenClaims.getId();
        Instant refreshTokenExpiresAt = refreshTokenClaims.getExpiration().toInstant();

        String senderEmail = refreshTokenClaims.getSubject(),
                refreshTokenEmail = accessTokenClaims.getSubject();
        if(!senderEmail.equals(refreshTokenEmail))
            throw new TokenNotAuthorizedException("Unauthorized operation!");

        revokedTokenService.revoke(accessTokenId, accessTokenExpiresAt);
        redisService.revokeToken(accessTokenId, accessTokenExpiresAt);
        revokedTokenService.revoke(refreshTokenId, refreshTokenExpiresAt);
        redisService.revokeToken(refreshTokenId, refreshTokenExpiresAt);

        SecurityContextHolder.clearContext();
    }

    @Transactional
    public Tokens refresh(String refreshToken) {
        Claims refreshTokenClaims = jwtUtil.extractClaims(refreshToken, TokenType.REFRESH);
        String refreshTokenId = refreshTokenClaims.getId();
        Instant refreshTokenExpiresAt = refreshTokenClaims.getExpiration().toInstant();

        if(redisService.isTokenRevoked(refreshTokenId) || revokedTokenService.isRevoked(refreshTokenId))
            throw new RevokedTokenException("Authentication Failed!");

        revokedTokenService.revoke(refreshTokenId, refreshTokenExpiresAt);
        redisService.revokeToken(refreshTokenId, refreshTokenExpiresAt);

        String email = refreshTokenClaims.getSubject();
        userService.getByEmail(email);

        return jwtUtil.generateTokens(email);
    }
}
