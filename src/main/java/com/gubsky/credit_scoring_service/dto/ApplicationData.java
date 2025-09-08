package com.gubsky.credit_scoring_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ApplicationData(
        UUID applicationId,
        String customerId,
        int termMonths,
        BigDecimal amount) {
}
