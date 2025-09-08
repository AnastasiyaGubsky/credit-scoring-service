package com.gubsky.credit_scoring_service.infra;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gubsky.credit_scoring_service.constants.AppConstants;
import com.gubsky.credit_scoring_service.dto.ApplicationData;
import com.gubsky.credit_scoring_service.dto.ScoringResult;
import com.gubsky.credit_scoring_service.entity.CreditScore;
import com.gubsky.credit_scoring_service.enums.Decision;
import com.gubsky.credit_scoring_service.repository.CreditScoreRepository;
import com.gubsky.credit_scoring_service.utils.CreditScoreUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class LoanApplicationListener {

    private final ObjectMapper objectMapper;
    private final CreditScoreRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CreditScoreUtils creditScoreUtils;

    @Autowired
    public LoanApplicationListener(ObjectMapper objectMapper, CreditScoreRepository repository,
                                   KafkaTemplate<String, Object> kafkaTemplate, CreditScoreUtils creditScoreUtils) {
        this.objectMapper = objectMapper;
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.creditScoreUtils = creditScoreUtils;
    }

    @KafkaListener(topics = AppConstants.LOAN_APPLICATIONS, groupId = AppConstants.GROUP_ID)
    public void handle(@Header(KafkaHeaders.RECEIVED_KEY) String key, @Payload String payload) {
        try {
            ApplicationData data = parseApplicationData(payload);
            if (repository.existsById(data.applicationId())) {
                return;
            }

            int score = creditScoreUtils.computeScore(data.amount(), data.termMonths());
            Decision decision = creditScoreUtils.determineDecision(score);

            Instant scoredAt = Instant.now();
            CreditScore cs = saveCreditScore(data.applicationId(), score, decision, scoredAt);

            sendScoringResult(data.applicationId(), score, decision, scoredAt);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private ApplicationData parseApplicationData(String payload) throws Exception {
        JsonNode node = objectMapper.readTree(payload);
        UUID appId = UUID.fromString(node.get("applicationId").asText());
        String customerId = node.get("customerId").asText();
        int termMonths = node.get("termMonths").asInt();
        BigDecimal amount = new BigDecimal(node.get("amount").asText());
        return new ApplicationData(appId, customerId, termMonths, amount);
    }

    private CreditScore saveCreditScore(UUID appId, int score, Decision decision, Instant scoredAt) {
        CreditScore cs = CreditScore.builder()
                .applicationId(appId)
                .score(score)
                .decision(decision)
                .scoredAt(scoredAt)
                .build();
        return repository.save(cs);
    }

    private void sendScoringResult(UUID appId, int score, Decision decision, Instant scoredAt) {
        ScoringResult result = new ScoringResult(appId.toString(), score, decision, scoredAt);
        kafkaTemplate.send(AppConstants.LOAN_SCORINGS, appId.toString(), result);
    }
}