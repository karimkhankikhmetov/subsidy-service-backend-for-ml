package kz.example.creditservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запрос на регистрацию пользователя")
public class RegisterRequest {

    @NotBlank(message = "БИН обязателен")
    @Size(min = 12, max = 12, message = "БИН должен содержать ровно 12 символов")
    @Schema(description = "Бизнес-идентификационный номер (БИН)", example = "123456789012")
    private String bin;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
    @Schema(description = "Пароль пользователя", example = "securePass123")
    private String password;
}
