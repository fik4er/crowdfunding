package ru.pcb.crowdfunding.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import ru.pcb.crowdfunding.dto.ParticipantRequest;
import ru.pcb.crowdfunding.dto.ParticipantResponse;
import ru.pcb.crowdfunding.endpoints.ParticipantApi;
import ru.pcb.crowdfunding.service.ParticipantService;

@RestController
@RequiredArgsConstructor
public class ParticipantController implements ParticipantApi {
    private final ParticipantService participantService;

    @Override
    public ParticipantResponse join(ParticipantRequest request) {
        return participantService.joinCampaign(request);
    }
}