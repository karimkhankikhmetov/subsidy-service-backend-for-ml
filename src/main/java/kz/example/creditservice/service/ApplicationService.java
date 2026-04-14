package kz.example.creditservice.service;

import kz.example.creditservice.dto.ApplicationRequest;
import kz.example.creditservice.dto.MlResponse;
import kz.example.creditservice.entity.Application;
import kz.example.creditservice.exception.MlServiceException;
import kz.example.creditservice.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    @Qualifier("mlRestClient")
    private final RestClient mlRestClient;

    // ──────────────────────────────────────────────────────────────────────
    // Подача заявки (пользователь)
    // ──────────────────────────────────────────────────────────────────────

    @Transactional
    public void submitApplication(ApplicationRequest request, String userBin) {
        log.debug("Отправка заявки в ML-сервис. БИН заявителя: {}, Пользователь: {}",
                request.getBin(), userBin);

        MlResponse mlResponse = callMlService(request);
        Application application = buildApplication(request, mlResponse, userBin);
        applicationRepository.save(application);

        log.info("Заявка сохранена. Id: {}, ml_score: {}", application.getId(), mlResponse.getMlScore());
    }

    // ──────────────────────────────────────────────────────────────────────
    // Все заявки, отсортированные по ML score (только админ)
    // ──────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Application> getAllSortedByMlScore() {
        return applicationRepository.findAllByOrderByMlScoreDesc();
    }

    // ──────────────────────────────────────────────────────────────────────
    // Private helpers
    // ──────────────────────────────────────────────────────────────────────

    private MlResponse callMlService(ApplicationRequest request) {
        try {
            MlResponse response = mlRestClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(MlResponse.class);

            if (response == null) {
                throw new MlServiceException("ML-сервис вернул пустой ответ");
            }

            log.debug("ML-ответ: ml_score={}, reasoning={}", response.getMlScore(), response.getReasoningBehindTheScore());
            return response;

        } catch (ResourceAccessException ex) {
            throw new MlServiceException("Таймаут или недоступность ML-сервиса: " + ex.getMessage(), ex);
        } catch (RestClientException ex) {
            throw new MlServiceException("Ошибка вызова ML-сервиса: " + ex.getMessage(), ex);
        }
    }

    private Application buildApplication(ApplicationRequest req, MlResponse ml, String userBin) {
        return Application.builder()
                .bin(req.getBin())
                .userBin(userBin)
                .fullName(req.getFullName())
                .requestedAmount(req.getRequestedAmount())
                .applicationDate(req.getApplicationDate())
                .businessPurpose(req.getBusinessPurpose())
                .hasEgissAccount(req.getHasEgissAccount())
                .noTaxDebt(req.getNoTaxDebt())
                .validLandPurpose(req.getValidLandPurpose())
                .profitGrowthPct(req.getProfitGrowthPct())
                .jobsCreated(req.getJobsCreated())
                .salaryFundGrowthPct(req.getSalaryFundGrowthPct())
                .taxGrowthPct(req.getTaxGrowthPct())
                .requestedAmountVsNormPct(req.getRequestedAmountVsNormPct())
                .productivityVsRegionalAvgPct(req.getProductivityVsRegionalAvgPct())
                .ecoTechStatus(req.getEcoTechStatus())
                .localizationLevel(req.getLocalizationLevel())
                .coopMembershipYears(req.getCoopMembershipYears())
                .mlScore(ml.getMlScore())
                .reasoningBehindTheScore(ml.getReasoningBehindTheScore())
                .build();
    }
}
