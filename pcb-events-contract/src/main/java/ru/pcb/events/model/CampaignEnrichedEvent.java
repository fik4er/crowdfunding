package ru.pcb.events.model;

public record CampaignEnrichedEvent(
        Long campaignId,
        Integer targetQuantity,
        Integer currentQuantity,
        String gerberUrl,
        Integer estimatedProductionDays,
        String complexityLevel
) implements PcbEvent {
}