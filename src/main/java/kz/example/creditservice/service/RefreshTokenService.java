package kz.example.creditservice.service;

import kz.example.creditservice.entity.RefreshToken;
import kz.example.creditservice.exception.TokenRefreshException;
import kz.example.creditservice.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    // ──────────────────────────────────────────────────────────────────────
    // Создание
    // ──────────────────────────────────────────────────────────────────────

    @Transactional
    public RefreshToken createRefreshToken(String userBin) {
        // Одна сессия — один refresh-токен: старые удаляем
        refreshTokenRepository.deleteAllByUserBin(userBin);

        RefreshToken token = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .userBin(userBin)
                .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
                .build();

        return refreshTokenRepository.save(token);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Валидация и обновление (rotation)
    // ──────────────────────────────────────────────────────────────────────

    /**
     * Проверяет токен, удаляет старый и возвращает новый (token rotation).
     */
    @Transactional
    public RefreshToken rotateRefreshToken(String tokenValue) {
        RefreshToken existing = refreshTokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new TokenRefreshException(
                        "Refresh-токен не найден или уже был использован"));

        if (existing.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(existing);
            throw new TokenRefreshException("Refresh-токен истёк. Выполните повторный вход.");
        }

        // Rotation: старый токен удаляем, выдаём новый
        refreshTokenRepository.delete(existing);

        RefreshToken newToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .userBin(existing.getUserBin())
                .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
                .build();

        return refreshTokenRepository.save(newToken);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Logout
    // ──────────────────────────────────────────────────────────────────────

    @Transactional
    public void revokeByUserBin(String userBin) {
        refreshTokenRepository.deleteAllByUserBin(userBin);
        log.info("Refresh-токены пользователя '{}' отозваны", userBin);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Автоочистка (каждый день в 03:00)
    // ──────────────────────────────────────────────────────────────────────

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeExpiredTokens() {
        refreshTokenRepository.deleteAllExpiredBefore(Instant.now());
        log.debug("Просроченные refresh-токены удалены");
    }
}
