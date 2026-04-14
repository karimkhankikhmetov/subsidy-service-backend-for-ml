package kz.example.creditservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title       = "Credit Service API",
        version     = "1.0",
        description = "Backend-сервис для регистрации, подачи заявок и выборки кандидатов. "
                    + "Для защищённых эндпоинтов: войдите через POST /api/auth/login, "
                    + "скопируйте access_token и вставьте в кнопку «Authorize» (без слова Bearer).",
        contact     = @Contact(name = "Dev Team")
    ),
    servers  = @Server(url = "http://localhost:8080", description = "Local"),
    security = @SecurityRequirement(name = "bearerAuth")   // глобально применяется ко всем операциям
)
@SecurityScheme(
    name        = "bearerAuth",
    type        = SecuritySchemeType.HTTP,
    scheme      = "bearer",
    bearerFormat = "JWT",
    in          = SecuritySchemeIn.HEADER,
    description = "Вставьте JWT access-токен, полученный из POST /api/auth/login. "
                + "Swagger сам добавит заголовок «Authorization: Bearer <токен>»."
)
public class OpenApiConfig {
    // Springdoc подхватывает аннотации автоматически — бин не нужен.
}
