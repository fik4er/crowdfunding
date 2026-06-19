package ru.pcb.crowdfunding.graphql.types;
public record PageInfoGql(int pageNumber, int pageSize, int totalPages, boolean last) {}