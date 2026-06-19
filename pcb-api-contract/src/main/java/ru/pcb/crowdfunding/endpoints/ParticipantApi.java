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
import ru.pcb.crowdfunding.dto.ParticipantRequest;
import ru.pcb.crowdfunding.dto.ParticipantResponse;

@Tag(name = "Participants", description = "Участие пользователей в сборах")
@RequestMapping(
        value = "/api/participants",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface ParticipantApi {

    @Operation(
            summary = "Присоединиться к сбору",
            description = """
                    Регистрирует пользователя как участника выбранного сбора.
                    Пользователь указывает ID сбора и количество плат, которое хочет заказать.
                    После присоединения рассчитывается итоговая сумма к оплате.
                    """,
            security = @SecurityRequirement(name = PcbApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(
            responseCode = "201",
            description = "Участник успешно присоединился к сбору",
            content = @Content(schema = @Schema(implementation = ParticipantResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Ошибка валидации или нарушение бизнес-правила: сбор уже отправлен на производство, превышено доступное количество",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь или сбор не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ParticipantResponse join(@Valid @RequestBody ParticipantRequest request);
}