package com.gubsky.credit_scoring_service.repository;

import com.gubsky.credit_scoring_service.entity.CreditScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CreditScoreRepository extends JpaRepository<CreditScore, UUID> {
}