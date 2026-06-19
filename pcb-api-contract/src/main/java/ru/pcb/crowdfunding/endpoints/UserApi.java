package ru.pcb.crowdfunding.endpoints;

import ru.pcb.crowdfunding.config.PcbApiContractConfig;
import ru.pcb.crowdfunding.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users", description = "Управление пользователями (заказчиками и авторами плат)")
@RequestMapping(value = "/api/users", produces = MediaType.APPLICATION_JSON_VALUE)
public interface UserApi {
    @Operation(
            summary = "Получить список пользователей",
            security = @SecurityRequirement(name = PcbApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Список пользователей")
    @GetMapping
    PagedModel<EntityModel<UserResponse>> getAllUsers(
            @Parameter(description = "Номер страницы", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size
    );
    @Operation(
            summary = "Получить пользователя по ID",
            security = @SecurityRequirement(name = PcbApiContractConfig.SECURITY_SCHEME_BEARER)
            )
    @ApiResponse(responseCode = "200", description = "Пользователь найден")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<UserResponse> getUserById(
            @Parameter(description = "ID пользователя", required = true, example = "1") @PathVariable Long id
    );

    @Operation(
            summary = "Регистрация/Создание пользователя",
            security = @SecurityRequirement(name = PcbApiContractConfig.SECURITY_SCHEME_BEARER)
            )
    @ApiResponse(responseCode = "201", description = "Пользователь создан")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<UserResponse>> createUser(@Valid @RequestBody UserRequest request);

    @Operation(
            summary = "Частичное обновление профиля (PATCH)",
            description = "Обновляет только переданные поля. Непереданные поля остаются без изменений.",
    security = @SecurityRequirement(name = PcbApiContractConfig.SECURITY_SCHEME_BEARER)
            )
    @ApiResponse(responseCode = "200", description = "Профиль обновлен")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Пользователь не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<UserResponse> patchUser(
            @Parameter(description = "ID пользователя", required = true, example = "1") @PathVariable Long id,
                    @Valid @RequestBody PatchUserRequest request
    );

    @Operation(
            summary = "Получить все созданные сборы пользователя (суб-ресурс)",
    security = @SecurityRequirement(name = PcbApiContractConfig.SECURITY_SCHEME_BEARER)
            )
    @ApiResponse(responseCode = "200", description = "Список сборов пользователя")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}/campaigns")
    PagedModel<EntityModel<CampaignResponse>> getCampaignsByUser(
            @Parameter(description = "ID пользователя", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "Номер страницы", example = "0") @RequestParam(defaultValue = "0") int page,
                    @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
            );
}