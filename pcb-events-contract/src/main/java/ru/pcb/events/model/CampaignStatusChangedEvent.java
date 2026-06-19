package ru.pcb.events.model;

public record CampaignStatusChangedEvent(
        Long campaignId,
        String oldStatus,
        String newStatus,
        Integer targetQuantity,
        Integer currentQuantity,
        String gerberUrl
) implements PcbEvent {}