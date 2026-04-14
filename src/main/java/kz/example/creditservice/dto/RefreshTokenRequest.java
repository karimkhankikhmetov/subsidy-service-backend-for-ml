package kz.example.creditservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запрос на обновление access-токена")
public class RefreshTokenRequest {

    @NotBlank(message = "Refresh-токен обязателен")
    @Schema(description = "Refresh-токен, полученный при логине", example = "550e8400-e29b-41d4-a716-446655440000")
    private String refreshToken;
}
