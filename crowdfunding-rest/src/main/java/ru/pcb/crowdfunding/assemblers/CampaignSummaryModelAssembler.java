package ru.pcb.crowdfunding.assemblers;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import ru.pcb.crowdfunding.controllers.CampaignController;
import ru.pcb.crowdfunding.dto.CampaignSummaryResponse;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CampaignSummaryModelAssembler implements RepresentationModelAssembler<CampaignSummaryResponse, EntityModel<CampaignSummaryResponse>> {

    @Override
    public EntityModel<CampaignSummaryResponse> toModel(CampaignSummaryResponse campaign) {
        return EntityModel.of(
                campaign,
                linkTo(methodOn(CampaignController.class).getCampaignById(campaign.id())).withSelfRel(),
                linkTo(methodOn(CampaignController.class).getAllCampaignsSummary(0, 20)).withRel("collection")
        );
    }
}