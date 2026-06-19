package ru.pcb.crowdfunding.dto;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record ParticipantResponse(
        Long id,
        UserResponse user,
        Long campaignId, // Передаем только ID, чтобы не тянуть вложенный объект целиком
        Integer quantity,
        BigDecimal amountDue, // Сколько всего должен заплатить
        BigDecimal amountPaid // Сколько уже заплатил
) {}