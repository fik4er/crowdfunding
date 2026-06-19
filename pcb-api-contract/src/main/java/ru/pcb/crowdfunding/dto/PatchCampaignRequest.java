package ru.pcb.crowdfunding.dto;

import ru.pcb.crowdfunding.validation.ValidGerberUrl;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

@Schema(description = "Частичное обновление сбора (PATCH). currentQuantity не принимается из публичного API и меняется только через оплаты.")
public record PatchCampaignRequest(
        String title,
        String description,
        @Min(1) Integer targetQuantity,
        @DecimalMin(value = "0.00", message = "Цена не может быть отрицательной") BigDecimal pricePerUnit,
        @Schema(description = "Допустимый статус сбора", allowableValues = {"WAITING", "SENT_TO_FACTORY"})
        String status,
        @ValidGerberUrl String gerberUrl
) {}
