package ru.pcb.crowdfunding.assemblers;

import ru.pcb.crowdfunding.dto.UserResponse;
import ru.pcb.crowdfunding.controllers.UserController;
import ru.pcb.crowdfunding.controllers.CampaignController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserModelAssembler implements RepresentationModelAssembler<UserResponse, EntityModel<UserResponse>> {

    @Override
    public EntityModel<UserResponse> toModel(UserResponse user) {
        return EntityModel.of(user,
                // self: GET /api/users/{id}
                linkTo(methodOn(UserController.class).getUserById(user.getId())).withSelfRel(),

                // campaigns: GET /api/users/{id}/campaigns
                linkTo(methodOn(UserController.class).getCampaignsByUser(user.getId(), 0, 20)).withRel("campaigns"),

                // collection: GET /api/users?page=0&size=20
                linkTo(methodOn(UserController.class).getAllUsers(0, 20)).withRel("collection"),

                // Задание 2: Дополнительные ссылки
                // update: PATCH /api/users/{id}
                linkTo(methodOn(UserController.class).patchUser(user.getId(), null)).withRel("update")
        );
    }
}