package kz.example.creditservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO для десериализации ответа от FastAPI ML-сервиса.
 * Структура идентична ApplicationRequest, но ml_score и reasoning заполнены реальными значениями.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class MlResponse {

    private String bin;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("requested_amount")
    private BigDecimal requestedAmount;

    @JsonProperty("application_date")
    private String applicationDate;

    @JsonProperty("business_purpose")
    private String businessPurpose;

    @JsonProperty("has_egiss_account")
    private Integer hasEgissAccount;

    @JsonProperty("no_tax_debt")
    private Integer noTaxDebt;

    @JsonProperty("valid_land_purpose")
    private Integer validLandPurpose;

    @JsonProperty("profit_growth_pct")
    private Double profitGrowthPct;

    @JsonProperty("jobs_created")
    private Integer jobsCreated;

    @JsonProperty("salary_fund_growth_pct")
    private Double salaryFundGrowthPct;

    @JsonProperty("tax_growth_pct")
    private Double taxGrowthPct;

    @JsonProperty("requested_amount_vs_norm_pct")
    private Double requestedAmountVsNormPct;

    @JsonProperty("productivity_vs_regional_avg_pct")
    private Double productivityVsRegionalAvgPct;

    @JsonProperty("eco_tech_status")
    private String ecoTechStatus;

    @JsonProperty("localization_level")
    private String localizationLevel;

    @JsonProperty("coop_membership_years")
    private Integer coopMembershipYears;

    /** Реальный ML-score */
    @JsonProperty("ml_score")
    private Double mlScore;

    /** Реальное обоснование от ML */
    @JsonProperty("reasoning_behind_the_score")
    private String reasoningBehindTheScore;
}
