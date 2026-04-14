package kz.example.creditservice.service;

import kz.example.creditservice.dto.LoginRequest;
import kz.example.creditservice.dto.LoginResponse;
import kz.example.creditservice.dto.RefreshTokenRequest;
import kz.example.creditservice.dto.RegisterRequest;
import kz.example.creditservice.entity.RefreshToken;
import kz.example.creditservice.entity.User;
import kz.example.creditservice.entity.UserRole;
import kz.example.creditservice.exception.BinAlreadyExistsException;
import kz.example.creditservice.repository.UserRepository;
import kz.example.creditservice.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider      jwtTokenProvider;
    private final RefreshTokenService   refreshTokenService;

    // ──────────────────────────────────────────────────────────────────────
    // Регистрация
    // ──────────────────────────────────────────────────────────────────────

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByBin(request.getBin())) {
            throw new BinAlreadyExistsException(request.getBin());
        }
        User user = User.builder()
                .bin(request.getBin())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.ROLE_USER)
                .build();
        userRepository.save(user);
        log.info("Зарегистрирован новый пользователь с БИН: {}", request.getBin());
    }

    // ──────────────────────────────────────────────────────────────────────
    // Логин — выдача access + refresh токенов
    // ──────────────────────────────────────────────────────────────────────

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getBin(), request.getPassword())
        );

        User user = userRepository.findByBin(request.getBin())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Пользователь с БИН '" + request.getBin() + "' не найден"));

        String accessToken   = jwtTokenProvider.generateToken(authentication);
        RefreshToken refresh = refreshTokenService.createRefreshToken(user.getBin());

        log.info("Пользователь '{}' вошёл в систему", user.getBin());
        return LoginResponse.of(accessToken, refresh.getToken(), user.getBin(), user.getRole().name());
    }

    // ──────────────────────────────────────────────────────────────────────
    // Обновление access-токена по refresh-токену
    // ──────────────────────────────────────────────────────────────────────

    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request) {
        // rotateRefreshToken валидирует и возвращает новый refresh-токен
        RefreshToken newRefresh = refreshTokenService.rotateRefreshToken(request.getRefreshToken());

        User user = userRepository.findByBin(newRefresh.getUserBin())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Пользователь с БИН '" + newRefresh.getUserBin() + "' не найден"));

        String accessToken = jwtTokenProvider.generateToken(user.getBin(), user.getRole().name());

        log.info("Access-токен обновлён для пользователя '{}'", user.getBin());
        return LoginResponse.of(accessToken, newRefresh.getToken(), user.getBin(), user.getRole().name());
    }

    // ──────────────────────────────────────────────────────────────────────
    // Logout — отзыв refresh-токена
    // ──────────────────────────────────────────────────────────────────────

    @Transactional
    public void logout(String userBin) {
        refreshTokenService.revokeByUserBin(userBin);
        log.info("Пользователь '{}' вышел из системы", userBin);
    }
}
