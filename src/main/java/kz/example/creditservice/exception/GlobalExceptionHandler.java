package kz.example.creditservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ──────────────────────────────────────────────────────────────────────────
    // Валидация (@Valid)
    // ──────────────────────────────────────────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            fieldErrors.put(field, error.getDefaultMessage());
        });

        return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Ошибка валидации",
                "errors", fieldErrors,
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // БИН уже существует
    // ──────────────────────────────────────────────────────────────────────────
    @ExceptionHandler(BinAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleBinConflict(BinAlreadyExistsException ex) {
        log.warn("Конфликт БИН: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", "error",
                "message", ex.getMessage(),
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // ML-сервис недоступен / ошибка
    // ──────────────────────────────────────────────────────────────────────────
    @ExceptionHandler(MlServiceException.class)
    public ResponseEntity<Map<String, Object>> handleMlService(MlServiceException ex) {
        log.error("Ошибка ML-сервиса: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", "error",
                "message", "ML-сервис недоступен: " + ex.getMessage(),
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Refresh-токен недействителен / истёк
    // ──────────────────────────────────────────────────────────────────────────
    @ExceptionHandler(kz.example.creditservice.exception.TokenRefreshException.class)
    public ResponseEntity<Map<String, Object>> handleTokenRefresh(
            kz.example.creditservice.exception.TokenRefreshException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "status", "error",
                "message", ex.getMessage(),
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 401 Unauthorized
    // ──────────────────────────────────────────────────────────────────────────
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "status", "error",
                "message", "Необходима аутентификация",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 403 Forbidden
    // ──────────────────────────────────────────────────────────────────────────
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleForbidden(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                "status", "error",
                "message", "Доступ запрещён",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Всё остальное
    // ──────────────────────────────────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("Непредвиденная ошибка: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", "error",
                "message", "Внутренняя ошибка сервера",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
