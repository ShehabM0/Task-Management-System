package taskmanagement.token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, String> {
    @Modifying
    @Query("""
        DELETE FROM RevokedToken t
        WHERE t.expiresAt <= :now
    """)
    void deleteExpiredTokens(@Param("now") Instant now);
}
