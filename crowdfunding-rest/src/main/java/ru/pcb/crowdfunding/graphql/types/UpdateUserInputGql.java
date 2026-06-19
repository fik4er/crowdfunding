package ru.pcb.crowdfunding.graphql.types;

public record UpdateUserInputGql(String firstName, String lastName, String email, String shippingAddress) {
}
