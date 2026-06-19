package ru.pcb.crowdfunding.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.pcb.crowdfunding.assemblers.CampaignModelAssembler;
import ru.pcb.crowdfunding.assemblers.CampaignSummaryModelAssembler;
import ru.pcb.crowdfunding.dto.CampaignRequest;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.CampaignSummaryResponse;
import ru.pcb.crowdfunding.dto.PagedResponse;
import ru.pcb.crowdfunding.dto.PatchCampaignRequest;
import ru.pcb.crowdfunding.dto.UpdateCampaignRequest;
import ru.pcb.crowdfunding.endpoints.CampaignApi;
import ru.pcb.crowdfunding.service.CampaignService;
import ru.pcb.crowdfunding.service.PaginationValidator;

@RestController
public class CampaignController implements CampaignApi {

    private final CampaignService campaignService;
    private final CampaignModelAssembler assembler;
    private final CampaignSummaryModelAssembler summaryAssembler;
    private final PagedResourcesAssembler<CampaignResponse> pagedAssembler;
    private final PagedResourcesAssembler<CampaignSummaryResponse> pagedSummaryAssembler;

    public CampaignController(
            CampaignService campaignService,
            CampaignModelAssembler assembler,
            CampaignSummaryModelAssembler summaryAssembler,
            PagedResourcesAssembler<CampaignResponse> pagedAssembler,
            PagedResourcesAssembler<CampaignSummaryResponse> pagedSummaryAssembler
    ) {
        this.campaignService = campaignService;
        this.assembler = assembler;
        this.summaryAssembler = summaryAssembler;
        this.pagedAssembler = pagedAssembler;
        this.pagedSummaryAssembler = pagedSummaryAssembler;
    }

    @Override
    public PagedModel<EntityModel<CampaignResponse>> getAllCampaigns(String status, int page, int size) {
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(page, size);

        PagedResponse<CampaignResponse> paged = campaignService.findAll(
                status,
                pageRequest.page(),
                pageRequest.size()
        );

        Page<CampaignResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );

        return pagedAssembler.toModel(springPage, assembler);
    }

    @Override
    public PagedModel<EntityModel<CampaignSummaryResponse>> getAllCampaignsSummary(int page, int size) {
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(page, size);

        PagedResponse<CampaignSummaryResponse> paged = campaignService.findAllSummary(
                pageRequest.page(),
                pageRequest.size()
        );

        Page<CampaignSummaryResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );

        return pagedSummaryAssembler.toModel(springPage, summaryAssembler);
    }

    @Override
    public PagedModel<EntityModel<CampaignResponse>> searchByTitle(String title, int page, int size) {
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(page, size);

        PagedResponse<CampaignResponse> paged = campaignService.searchByTitle(
                title,
                pageRequest.page(),
                pageRequest.size()
        );

        Page<CampaignResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );

        return pagedAssembler.toModel(springPage, assembler);
    }

    @Override
    public EntityModel<CampaignResponse> getCampaignById(Long id) {
        return assembler.toModel(campaignService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<CampaignResponse>> createCampaign(CampaignRequest request) {
        CampaignResponse created = campaignService.create(request);
        EntityModel<CampaignResponse> model = assembler.toModel(created);

        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<CampaignResponse> updateCampaign(Long id, UpdateCampaignRequest request) {
        return assembler.toModel(campaignService.update(id, request));
    }

    @Override
    public EntityModel<CampaignResponse> patchCampaign(Long id, PatchCampaignRequest request) {
        campaignService.patch(id, request);
        return assembler.toModel(campaignService.findById(id));
    }

    @Override
    public void deleteCampaign(Long id) {
        campaignService.delete(id);
    }
}