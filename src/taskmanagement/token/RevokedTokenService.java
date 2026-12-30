package taskmanagement.token;

import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RevokedTokenService {

    private final RevokedTokenRepository revokedTokenRepository;

    public RevokedTokenService(RevokedTokenRepository revokedTokenRepository) {
        this.revokedTokenRepository = revokedTokenRepository;
    }

    @Transactional
    public void revoke(String id, Instant expiresAt) {
        RevokedToken revokedToken = new RevokedToken(id, expiresAt);
        revokedTokenRepository.save(revokedToken);
    }

    public boolean isRevoked(String id) {
        return revokedTokenRepository.existsById(id);
    }

    @Scheduled(cron = "@daily")
    @Transactional
    public void cleanupExpiredTokens() {
        revokedTokenRepository.deleteExpiredTokens(Instant.now());
    }
}
