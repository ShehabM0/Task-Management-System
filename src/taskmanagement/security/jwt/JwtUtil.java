package taskmanagement.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import taskmanagement.token.TokenType;
import taskmanagement.token.dto.Tokens;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtUtil {
    private final SecretKey accessKey, refreshKey;
    private final Long accessExp, refreshExp; // ms

    public JwtUtil(
            @Value("${access.secret}") String accessSecret,
            @Value("${refresh.secret}") String refreshSecret,
            @Value("${access.exp}") Long accessExp,
            @Value("${refresh.exp}") Long refreshExp
    ) {
        this.accessKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(accessSecret));
        this.refreshKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(refreshSecret));
        this.accessExp = accessExp;
        this.refreshExp = refreshExp;
    }

    public Tokens generateTokens(String email) {
        Instant now = Instant.now();
        String accessToken = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(email)
                .claim("type", TokenType.ACCESS.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(accessExp)))
                .signWith(accessKey)
                .compact();
        String refreshToken = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(email)
                .claim("type", TokenType.REFRESH.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(refreshExp)))
                .signWith(refreshKey)
                .compact();
        return Tokens.from(accessToken, refreshToken);
    }

    // Verifies signature, expiry. Throws JwtException
    public Claims extractClaims(String token, TokenType type) {
        return Jwts.parser()
                .verifyWith(type == TokenType.ACCESS ? accessKey : refreshKey)
                .require("type", type.name()) // in case of accessKey == refreshKey
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
