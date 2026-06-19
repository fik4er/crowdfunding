package ru.pcb.crowdfunding.dto;

import ru.pcb.crowdfunding.validation.ValidGerberUrl;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "Полное обновление сбора (PUT)")
public record UpdateCampaignRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull @Min(1) Integer targetQuantity,
        @NotNull @DecimalMin(value = "0.00", message = "Цена не может быть отрицательной") BigDecimal pricePerUnit,
        @ValidGerberUrl String gerberUrl,
        @NotBlank
        @Schema(description = "Допустимый статус сбора", allowableValues = {"WAITING", "SENT_TO_FACTORY"})
        String status
) {}
