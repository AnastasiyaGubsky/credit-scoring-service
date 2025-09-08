package com.gubsky.credit_scoring_service.entity;

import com.gubsky.credit_scoring_service.enums.Decision;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "credit_score")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditScore {

    @Id
    @Column(name = "application_id", nullable = false, updatable = false)
    private UUID applicationId;

    @Column(nullable = false)
    private int score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Decision decision;

    @Column(name = "scored_at", nullable = false)
    private Instant scoredAt;
}