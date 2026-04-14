package kz.example.creditservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kz.example.creditservice.dto.ApiResponse;
import kz.example.creditservice.dto.ApplicationRequest;
import kz.example.creditservice.entity.Application;
import kz.example.creditservice.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Заявки", description = "Подача заявки на кредит/субсидию")
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/applications  — подать заявку (USER / ADMIN)
    // ──────────────────────────────────────────────────────────────────────

    @Operation(
        summary  = "Подать заявку",
        description = "Принимает заявку, вызывает ML-сервис, сохраняет результат в БД.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202", description = "Заявка принята"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Ошибка валидации"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Не авторизован"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "ML-сервис недоступен")
    })
    @PostMapping
    public ResponseEntity<ApiResponse> submit(
            @Valid @RequestBody ApplicationRequest request,
            @AuthenticationPrincipal String userBin) {          // principal = bin (String) из JWT-фильтра

        applicationService.submitApplication(request, userBin);
        return ResponseEntity.accepted().body(ApiResponse.of("accepted"));
    }

    // ──────────────────────────────────────────────────────────────────────
    // GET /api/applications/all  — все заявки по ML score (только ADMIN)
    // ──────────────────────────────────────────────────────────────────────

    @Operation(
        summary  = "Все заявки, отсортированные по ML score",
        description = "Возвращает полный список заявок в порядке убывания ml_score. Доступно только администратору.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description  = "Список заявок",
            content      = @Content(array = @ArraySchema(schema = @Schema(implementation = Application.class)))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Не авторизован"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Доступ запрещён")
    })
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Application>> getAllSortedByScore() {
        return ResponseEntity.ok(applicationService.getAllSortedByMlScore());
    }
}
