package ru.pcb.crowdfunding.endpoints;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import ru.pcb.crowdfunding.config.PcbApiContractConfig;
import ru.pcb.crowdfunding.dto.ErrorResponse;
import ru.pcb.crowdfunding.dto.PaymentRequest;
import ru.pcb.crowdfunding.dto.PaymentResponse;

@Tag(name = "Payments", description = "Оплаты участия в сборах")
@RequestMapping(
        value = "/api/payments",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface PaymentApi {

    @Operation(
            summary = "Оплатить участие в сборе",
            description = """
                    Создаёт платёж по участию пользователя в сборе.
                    Сумма платежа не должна превышать остаток к оплате.
                    После полной оплаты участника увеличивается текущее количество оплаченных плат в сборе.
                    Если целевое количество достигнуто, сбор переводится в статус SENT_TO_FACTORY.
                    """,
            security = @SecurityRequirement(name = PcbApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(
            responseCode = "201",
            description = "Платёж успешно создан",
            content = @Content(schema = @Schema(implementation = PaymentResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Ошибка валидации или нарушение бизнес-правила: превышение остатка к оплате, повторная оплата, оплата завершённого сбора",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Участник или сбор не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    PaymentResponse pay(@Valid @RequestBody PaymentRequest request);
}