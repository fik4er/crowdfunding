package ru.pcb.crowdfunding.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на создание пользователя")
public record UserRequest(
        @NotBlank(message = "Имя не может быть пустым") String firstName,
        @NotBlank(message = "Фамилия не может быть пустой") String lastName,
        @Email(message = "Некорректный email") String email,
        @NotBlank(message = "Почтовый адрес обязателен") @Size(max = 500) String shippingAddress
) {}