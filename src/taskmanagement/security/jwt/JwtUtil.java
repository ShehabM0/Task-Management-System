package taskmanagement.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtUtil {
    private final SecretKey key;
    private final Long jwtExp; // ms

    public JwtUtil(@Value("${jwt.secret}") String jwtSecret,
                   @Value("${jwt.exp}") Long jwtExp) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        this.jwtExp = jwtExp;
    }

    public String generateToken(String email) {
        Instant now = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(jwtExp)))
                .signWith(key)
                .compact();
    }

    // Verifies signature, expiry. Throws JwtException
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
