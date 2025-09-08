package com.gubsky.credit_scoring_service.dto;

import com.gubsky.credit_scoring_service.enums.Decision;

import java.time.Instant;

public record ScoringResult(
        String applicationId,
        int score,
        Decision decision,
        Instant scoredAt) {
}