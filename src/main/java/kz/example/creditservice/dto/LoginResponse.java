package kz.example.creditservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Ответ после успешной аутентификации")
public class LoginResponse {

    @Schema(description = "JWT access-токен (срок: 24 ч)")
    private String accessToken;

    @Schema(description = "Тип токена", example = "Bearer")
    private String tokenType;

    @Schema(description = "Refresh-токен для обновления access-токена (срок: 7 дней)")
    private String refreshToken;

    @Schema(description = "БИН пользователя", example = "123456789012")
    private String bin;

    @Schema(description = "Роль пользователя", example = "ROLE_USER")
    private String role;

    public static LoginResponse of(String accessToken, String refreshToken, String bin, String role) {
        return new LoginResponse(accessToken, "Bearer", refreshToken, bin, role);
    }
}
