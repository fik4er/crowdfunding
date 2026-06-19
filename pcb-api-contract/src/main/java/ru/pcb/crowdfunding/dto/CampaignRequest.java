package ru.pcb.crowdfunding.dto;

import ru.pcb.crowdfunding.validation.ValidGerberUrl;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "Создание нового сбора на печатную плату")
public record CampaignRequest(
        @NotBlank(message = "Название обязательно") String title,
        String description,
        @NotNull(message = "Целевое количество обязательно") @Min(1) Integer targetQuantity,
        @NotNull(message = "Цена за единицу обязательна")
        @DecimalMin(value = "0.00", message = "Цена не может быть отрицательной") BigDecimal pricePerUnit,
        @ValidGerberUrl String gerberUrl,
        @NotNull(message = "ID пользователя (автора) обязателен") Long authorId
) {}