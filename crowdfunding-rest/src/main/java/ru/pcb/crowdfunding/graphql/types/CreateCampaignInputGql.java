package ru.pcb.crowdfunding.graphql.types;
public record CreateCampaignInputGql(String title, String description, Integer targetQuantity, Double pricePerUnit, String gerberUrl, String authorId) {}
