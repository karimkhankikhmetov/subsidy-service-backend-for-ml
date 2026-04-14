package kz.example.creditservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Заявка на получение кредита/субсидии")
public class ApplicationRequest {

    @NotBlank(message = "БИН обязателен")
    @Schema(example = "123456789012")
    private String bin;

    @NotBlank(message = "Полное наименование обязательно")
    @JsonProperty("full_name")
    @Schema(example = "ТОО Агро Казахстан")
    private String fullName;

    @NotNull(message = "Запрашиваемая сумма обязательна")
    @JsonProperty("requested_amount")
    @Schema(example = "5000000")
    private BigDecimal requestedAmount;

    @NotBlank(message = "Дата заявки обязательна")
    @JsonProperty("application_date")
    @Schema(example = "2025-01-15")
    private String applicationDate;

    @NotBlank(message = "Цель бизнеса обязательна")
    @JsonProperty("business_purpose")
    @Schema(example = "Расширение животноводческого производства")
    private String businessPurpose;

    @NotNull(message = "Наличие аккаунта ЭГИСС обязательно")
    @JsonProperty("has_egiss_account")
    @Schema(example = "1")
    private Integer hasEgissAccount;

    @NotNull(message = "Статус налоговой задолженности обязателен")
    @JsonProperty("no_tax_debt")
    @Schema(example = "1")
    private Integer noTaxDebt;

    @NotNull(message = "Статус целевого назначения земли обязателен")
    @JsonProperty("valid_land_purpose")
    @Schema(example = "1")
    private Integer validLandPurpose;

    @NotNull(message = "Рост прибыли (%) обязателен")
    @JsonProperty("profit_growth_pct")
    @Schema(example = "12.5")
    private Double profitGrowthPct;

    @NotNull(message = "Количество созданных рабочих мест обязательно")
    @JsonProperty("jobs_created")
    @Schema(example = "10")
    private Integer jobsCreated;

    @NotNull(message = "Рост фонда оплаты труда (%) обязателен")
    @JsonProperty("salary_fund_growth_pct")
    @Schema(example = "8.0")
    private Double salaryFundGrowthPct;

    @NotNull(message = "Рост налоговых платежей (%) обязателен")
    @JsonProperty("tax_growth_pct")
    @Schema(example = "5.5")
    private Double taxGrowthPct;

    @NotNull(message = "Отношение суммы к норме (%) обязательно")
    @JsonProperty("requested_amount_vs_norm_pct")
    @Schema(example = "75.0")
    private Double requestedAmountVsNormPct;

    @NotNull(message = "Производительность к региональному среднему (%) обязательна")
    @JsonProperty("productivity_vs_regional_avg_pct")
    @Schema(example = "110.0")
    private Double productivityVsRegionalAvgPct;

    @NotBlank(message = "Эко/тех статус обязателен")
    @JsonProperty("eco_tech_status")
    @Schema(example = "GREEN")
    private String ecoTechStatus;

    @NotBlank(message = "Уровень локализации обязателен")
    @JsonProperty("localization_level")
    @Schema(example = "HIGH")
    private String localizationLevel;

    @NotNull(message = "Лет членства в кооперативе обязательно")
    @JsonProperty("coop_membership_years")
    @Schema(example = "3")
    private Integer coopMembershipYears;

    /**
     * Заглушка от фронта — будет перезаписана ML-ответом.
     */
    @JsonProperty("ml_score")
    @Schema(example = "0", description = "Заглушка — перезаписывается ML-сервисом")
    private Double mlScore;

    /**
     * Заглушка от фронта — будет перезаписана ML-ответом.
     */
    @JsonProperty("reasoning_behind_the_score")
    @Schema(example = "", description = "Заглушка — перезаписывается ML-сервисом")
    private String reasoningBehindTheScore;
}
