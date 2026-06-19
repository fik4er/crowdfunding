package ru.pcb.crowdfunding.assemblers;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.controllers.CampaignController;
import ru.pcb.crowdfunding.controllers.UserController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CampaignModelAssembler implements RepresentationModelAssembler<CampaignResponse, EntityModel<CampaignResponse>> {
    @Override
    public EntityModel<CampaignResponse> toModel(CampaignResponse campaign) {
        return EntityModel.of(campaign,
                linkTo(methodOn(CampaignController.class).getCampaignById(campaign.getId())).withSelfRel(),
                linkTo(methodOn(CampaignController.class).getAllCampaigns(null, 0, 20)).withRel("collection"),
                linkTo(methodOn(UserController.class).getUserById(campaign.getAuthor().getId())).withRel("author"),
                linkTo(methodOn(CampaignController.class).updateCampaign(campaign.getId(), null)).withRel("update"),
                linkTo(CampaignController.class).slash(campaign.getId()).withRel("delete")
        );
    }
}