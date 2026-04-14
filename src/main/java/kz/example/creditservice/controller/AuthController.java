package kz.example.creditservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kz.example.creditservice.dto.ApiResponse;
import kz.example.creditservice.dto.LoginRequest;
import kz.example.creditservice.dto.LoginResponse;
import kz.example.creditservice.dto.RefreshTokenRequest;
import kz.example.creditservice.dto.RegisterRequest;
import kz.example.creditservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Аутентификация", description = "Регистрация, вход, обновление и выход")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/auth/register
    // ──────────────────────────────────────────────────────────────────────

    @Operation(summary = "Регистрация нового пользователя",
               description = "Регистрирует пользователя по БИН + пароль. БИН должен быть уникальным (12 символов).")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
            description = "Пользователь успешно зарегистрирован",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Ошибка валидации"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "БИН уже занят")
    })
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of("Пользователь с БИН '" + request.getBin() + "' успешно зарегистрирован"));
    }

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/auth/login
    // ──────────────────────────────────────────────────────────────────────

    @Operation(summary = "Вход в систему",
               description = "Возвращает JWT access-токен (24 ч) и refresh-токен (7 дней).")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
            description = "Успешная аутентификация",
            content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Ошибка валидации"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Неверный БИН или пароль")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/auth/refresh
    // ──────────────────────────────────────────────────────────────────────

    @Operation(summary = "Обновление access-токена",
               description = "Принимает refresh-токен, возвращает новый access-токен и новый refresh-токен (rotation). "
                           + "Старый refresh-токен становится недействительным.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
            description = "Токены успешно обновлены",
            content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
            description = "Refresh-токен недействителен или истёк")
    })
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/auth/logout
    // ──────────────────────────────────────────────────────────────────────

    @Operation(summary = "Выход из системы",
               description = "Отзывает refresh-токен текущего пользователя. Требует JWT.",
               security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Выход выполнен"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Не авторизован")
    })
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(@AuthenticationPrincipal String userBin) {
        authService.logout(userBin);
        return ResponseEntity.ok(ApiResponse.of("Выход выполнен"));
    }
}
