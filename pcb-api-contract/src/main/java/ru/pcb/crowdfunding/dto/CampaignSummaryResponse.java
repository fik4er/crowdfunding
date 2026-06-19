package ru.pcb.crowdfunding.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Краткая информация о сборе на печатную плату")
public record CampaignSummaryResponse(
        @Schema(description = "Идентификатор сбора", example = "1")
        Long id,

        @Schema(description = "Название сбора", example = "Arduino Shield PCB")
        String title,

        @Schema(description = "Текущее количество оплаченных плат", example = "8")
        Integer currentQuantity,

        @Schema(description = "Целевое количество плат", example = "20")
        Integer targetQuantity,

        @Schema(description = "Статус сбора", example = "WAITING")
        String status
) {
}