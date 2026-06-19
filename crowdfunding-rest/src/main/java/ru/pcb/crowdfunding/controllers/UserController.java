package ru.pcb.crowdfunding.controllers;

import ru.pcb.crowdfunding.assemblers.CampaignModelAssembler;
import ru.pcb.crowdfunding.assemblers.UserModelAssembler;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.PagedResponse;
import ru.pcb.crowdfunding.dto.PatchUserRequest;
import ru.pcb.crowdfunding.dto.UserRequest;
import ru.pcb.crowdfunding.dto.UserResponse;
import ru.pcb.crowdfunding.endpoints.UserApi;
import ru.pcb.crowdfunding.service.CampaignService;
import ru.pcb.crowdfunding.service.PaginationValidator;
import ru.pcb.crowdfunding.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController implements UserApi {
    private final CampaignService campaignService;
    private final CampaignModelAssembler campaignModelAssembler;
    private final PagedResourcesAssembler<CampaignResponse> pagedCampaignsAssembler;
    private final UserService userService;
    private final UserModelAssembler userModelAssembler;
    private final PagedResourcesAssembler<UserResponse> pagedUsersAssembler;

    public UserController(
            CampaignService campaignService,
            CampaignModelAssembler campaignModelAssembler,
            PagedResourcesAssembler<CampaignResponse> pagedCampaignsAssembler,
            UserService userService,
            UserModelAssembler userModelAssembler,
            PagedResourcesAssembler<UserResponse> pagedUsersAssembler
    ) {
        this.campaignService = campaignService;
        this.campaignModelAssembler = campaignModelAssembler;
        this.pagedCampaignsAssembler = pagedCampaignsAssembler;
        this.userService = userService;
        this.userModelAssembler = userModelAssembler;
        this.pagedUsersAssembler = pagedUsersAssembler;
    }

    @Override
    public EntityModel<UserResponse> getUserById(Long id) {
        return userModelAssembler.toModel(userService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<UserResponse>> createUser(UserRequest request) {
        UserResponse created = userService.create(request);
        EntityModel<UserResponse> model = userModelAssembler.toModel(created);

        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<UserResponse> patchUser(Long id, PatchUserRequest request) {
        return userModelAssembler.toModel(userService.patchUser(id, request));
    }

    @Override
    public PagedModel<EntityModel<CampaignResponse>> getCampaignsByUser(Long id, int page, int size) {
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(page, size);

        userService.findById(id);

        PagedResponse<CampaignResponse> paged = campaignService.findAllByAuthorId(
                id,
                pageRequest.page(),
                pageRequest.size()
        );

        Page<CampaignResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );

        return pagedCampaignsAssembler.toModel(springPage, campaignModelAssembler);
    }

    @Override
    public PagedModel<EntityModel<UserResponse>> getAllUsers(int page, int size) {
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(page, size);

        PagedResponse<UserResponse> paged = userService.findAll(
                pageRequest.page(),
                pageRequest.size()
        );

        Page<UserResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );

        return pagedUsersAssembler.toModel(springPage, userModelAssembler);
    }
}