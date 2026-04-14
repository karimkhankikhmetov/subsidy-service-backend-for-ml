package kz.example.creditservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** BIN заявителя */
    @Column(nullable = false, length = 12)
    private String bin;

    /** BIN авторизованного пользователя, подавшего заявку */
    @Column(nullable = false, length = 12)
    private String userBin;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal requestedAmount;

    @Column(nullable = false)
    private String applicationDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String businessPurpose;

    @Column(nullable = false)
    private Integer hasEgissAccount;

    @Column(nullable = false)
    private Integer noTaxDebt;

    @Column(nullable = false)
    private Integer validLandPurpose;

    @Column(nullable = false)
    private Double profitGrowthPct;

    @Column(nullable = false)
    private Integer jobsCreated;

    @Column(nullable = false)
    private Double salaryFundGrowthPct;

    @Column(nullable = false)
    private Double taxGrowthPct;

    @Column(nullable = false)
    private Double requestedAmountVsNormPct;

    @Column(nullable = false)
    private Double productivityVsRegionalAvgPct;

    @Column(nullable = false, length = 100)
    private String ecoTechStatus;

    @Column(nullable = false, length = 100)
    private String localizationLevel;

    @Column(nullable = false)
    private Integer coopMembershipYears;

    /** ML-score — заполняется ответом от ML-сервиса */
    @Column(nullable = false)
    private Double mlScore;

    /** Обоснование от ML-сервиса */
    @Column(columnDefinition = "TEXT")
    private String reasoningBehindTheScore;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
