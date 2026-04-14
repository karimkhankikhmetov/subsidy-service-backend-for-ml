package kz.example.creditservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запрос на вход в систему")
public class LoginRequest {

    @NotBlank(message = "БИН обязателен")
    @Schema(description = "Бизнес-идентификационный номер (БИН)", example = "123456789012")
    private String bin;

    @NotBlank(message = "Пароль обязателен")
    @Schema(description = "Пароль пользователя", example = "securePass123")
    private String password;
}
