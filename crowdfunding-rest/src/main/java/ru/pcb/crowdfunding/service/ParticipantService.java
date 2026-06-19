package ru.pcb.crowdfunding.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.ParticipantRequest;
import ru.pcb.crowdfunding.dto.ParticipantResponse;
import ru.pcb.crowdfunding.dto.UserResponse;
import ru.pcb.crowdfunding.exception.BusinessRuleViolationException;
import ru.pcb.crowdfunding.exception.ResourceNotFoundException;
import ru.pcb.crowdfunding.storage.InMemoryStorage;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ParticipantService {
    private final InMemoryStorage storage;
    private final UserService userService;
    private final CampaignService campaignService;

    public ParticipantResponse joinCampaign(ParticipantRequest request) {
        synchronized (storage) {
            UserResponse user = userService.findById(request.userId());
            CampaignResponse campaign = campaignService.findById(request.campaignId());

            validateCampaignIsOpenForJoining(campaign);
            validateCampaignCapacity(campaign, request.quantity());

            long id = storage.participantIdGenerator.getAndIncrement();

            BigDecimal amountDue = campaign.getPricePerUnit()
                    .multiply(BigDecimal.valueOf(request.quantity()));

            ParticipantResponse participant = ParticipantResponse.builder()
                    .id(id)
                    .user(user)
                    .campaignId(campaign.getId())
                    .quantity(request.quantity())
                    .amountDue(amountDue)
                    .amountPaid(BigDecimal.ZERO)
                    .build();

            storage.participants.put(id, participant);
            return participant;
        }
    }

    public ParticipantResponse findById(Long id) {
        ParticipantResponse participant = storage.participants.get(id);

        if (participant == null) {
            throw new ResourceNotFoundException("Участник", id);
        }

        return participant;
    }

    private void validateCampaignIsOpenForJoining(CampaignResponse campaign) {
        if (CampaignStatus.isSentToFactory(campaign.getStatus())) {
            throw new BusinessRuleViolationException(
                    "Нельзя присоединиться к сбору id=%d: сбор уже отправлен на производство"
                            .formatted(campaign.getId())
            );
        }
    }

    private void validateCampaignCapacity(CampaignResponse campaign, Integer requestedQuantity) {
        int totalReservedQuantity = storage.participants.values().stream()
                .filter(participant -> campaign.getId().equals(participant.campaignId()))
                .mapToInt(ParticipantResponse::quantity)
                .sum();

        int requestedTotalQuantity = totalReservedQuantity + requestedQuantity;

        if (requestedTotalQuantity > campaign.getTargetQuantity()) {
            throw new BusinessRuleViolationException(
                    "Нельзя присоединиться к сбору id=%d: запрошенное количество превышает доступный остаток. Зарезервировано=%d, запрошено=%d, целевое количество=%d"
                            .formatted(
                                    campaign.getId(),
                                    totalReservedQuantity,
                                    requestedQuantity,
                                    campaign.getTargetQuantity()
                            )
            );
        }
    }
}