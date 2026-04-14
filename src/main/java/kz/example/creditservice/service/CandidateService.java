package kz.example.creditservice.service;

import kz.example.creditservice.dto.CandidateResponse;
import kz.example.creditservice.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CandidateService {

    private static final double ML_SCORE_THRESHOLD = 60.0;

    private final ApplicationRepository applicationRepository;

    @Transactional(readOnly = true)
    public List<CandidateResponse> getTopCandidates() {
        log.debug("Запрос кандидатов с ml_score > {}", ML_SCORE_THRESHOLD);

        return applicationRepository
                .findAllByMlScoreGreaterThan(ML_SCORE_THRESHOLD)
                .stream()
                .map(app -> CandidateResponse.builder()
                        .bin(app.getBin())
                        .fullName(app.getFullName())
                        .requestedAmount(app.getRequestedAmount())
                        .applicationDate(app.getApplicationDate())
                        .mlScore(app.getMlScore())
                        .reasoningBehindTheScore(app.getReasoningBehindTheScore())
                        .build())
                .toList();
    }
}
