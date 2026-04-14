package kz.example.creditservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Кандидат с высоким ML-score (> 60)")
public class CandidateResponse {

    @Schema(example = "123456789012")
    private String bin;

    @JsonProperty("full_name")
    @Schema(example = "ТОО Агро Казахстан")
    private String fullName;

    @JsonProperty("requested_amount")
    @Schema(example = "5000000")
    private BigDecimal requestedAmount;

    @JsonProperty("application_date")
    @Schema(example = "2025-01-15")
    private String applicationDate;

    @JsonProperty("ml_score")
    @Schema(example = "78.5")
    private Double mlScore;

    @JsonProperty("reasoning_behind_the_score")
    @Schema(example = "Высокий рост прибыли и стабильная налоговая история")
    private String reasoningBehindTheScore;
}
