package kz.example.creditservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import kz.example.creditservice.dto.CandidateResponse;
import kz.example.creditservice.service.CandidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Кандидаты", description = "Выборка кандидатов с высоким ML-score (только для администраторов)")
@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    @Operation(
        summary     = "Список лучших кандидатов",
        description = "Возвращает заявки с ml_score > 60. Доступно только администраторам. Требует Basic Auth.",
        security    = @SecurityRequirement(name = "basicAuth")
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description  = "Список кандидатов",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CandidateResponse.class)))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description  = "Необходима аутентификация"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description  = "Доступ разрешён только администраторам"
        )
    })
    @GetMapping("/top")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<CandidateResponse>> getTopCandidates() {
        return ResponseEntity.ok(candidateService.getTopCandidates());
    }
}
