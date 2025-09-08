package com.gubsky.credit_scoring_service.utils;

import com.gubsky.credit_scoring_service.enums.Decision;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CreditScoreUtils {

    public int computeScore(BigDecimal amount, int termMonths) {
        int base = 720;
        int step = 10;
        BigDecimal monthly = amount.divide(BigDecimal.valueOf(termMonths), RoundingMode.HALF_UP);
        int penaltyMonthly = monthly.divide(BigDecimal.valueOf(500), RoundingMode.HALF_UP).intValue() * step;
        int score = base - penaltyMonthly;
        return Math.max(300, Math.min(850, score));
    }

    public Decision determineDecision(int score) {
        return score >= 600 ? Decision.APPROVED : Decision.REJECTED;
    }
}