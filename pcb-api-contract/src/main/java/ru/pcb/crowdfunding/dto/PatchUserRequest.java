package ru.pcb.crowdfunding.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

@Schema(description = "Частичное обновление профиля пользователя. Null поля не обновляются.")
public record PatchUserRequest(
        String firstName,
        String lastName,
        @Email String email,
        @Size(max = 500) String shippingAddress
) {}