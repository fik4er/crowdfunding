package ru.pcb.crowdfunding.endpoints;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.pcb.crowdfunding.dto.CampaignRequest;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.CampaignSummaryResponse;
import ru.pcb.crowdfunding.dto.PatchCampaignRequest;
import ru.pcb.crowdfunding.dto.UpdateCampaignRequest;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Campaigns", description = "Управление сборами")
@RequestMapping(value = "/api/campaigns", produces = MediaType.APPLICATION_JSON_VALUE)
public interface CampaignApi {

    @Operation(summary = "Список сборов")
    @GetMapping
    PagedModel<EntityModel<CampaignResponse>> getAllCampaigns(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @Operation(summary = "Краткий список сборов")
    @GetMapping("/summary")
    PagedModel<EntityModel<CampaignSummaryResponse>> getAllCampaignsSummary(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @Operation(summary = "Поиск сборов по названию")
    @GetMapping("/search")
    PagedModel<EntityModel<CampaignResponse>> searchByTitle(
            @Parameter(description = "Поиск по названию", example = "Arduino") @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );

    @Operation(summary = "Сбор по ID")
    @GetMapping("/{id}")
    EntityModel<CampaignResponse> getCampaignById(@PathVariable Long id);

    @Operation(summary = "Создать сбор")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<CampaignResponse>> createCampaign(@Valid @RequestBody CampaignRequest request);

    @Operation(summary = "Обновить сбор (PUT)")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<CampaignResponse> updateCampaign(@PathVariable Long id, @Valid @RequestBody UpdateCampaignRequest request);

    @Operation(summary = "Частично обновить сбор (PATCH)")
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<CampaignResponse> patchCampaign(@PathVariable Long id, @Valid @RequestBody PatchCampaignRequest request);

    @Operation(summary = "Удалить сбор")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCampaign(@PathVariable Long id);
}