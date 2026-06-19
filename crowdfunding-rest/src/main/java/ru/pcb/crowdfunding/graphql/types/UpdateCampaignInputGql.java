package ru.pcb.crowdfunding.graphql.types;

public record UpdateCampaignInputGql(String title, String description, Integer targetQuantity,
                                     Double pricePerUnit, String status, String gerberUrl) {
}
