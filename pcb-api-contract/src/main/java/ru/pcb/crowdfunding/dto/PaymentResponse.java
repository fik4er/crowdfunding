package ru.pcb.crowdfunding.dto;

import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;

@Builder
public record PaymentResponse(
        Long id,
        Long participantId,
        BigDecimal amount,
        String status, // Например, "COMPLETED"
        Instant createdAt
) {}