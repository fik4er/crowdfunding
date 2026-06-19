package ru.pcb.crowdfunding.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ParticipantRequest(
        @NotNull Long userId,
        @NotNull Long campaignId,
        @NotNull @Min(1) Integer quantity
) {}