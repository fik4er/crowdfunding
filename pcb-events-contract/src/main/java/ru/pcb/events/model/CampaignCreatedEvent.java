package ru.pcb.events.model;
public record CampaignCreatedEvent(Long campaignId, String title, String gerberUrl) implements PcbEvent {}