package ru.pcb.crowdfunding.graphql.types;
import ru.pcb.crowdfunding.dto.UserResponse;
import java.util.List;
public record UserConnectionGql(List<UserResponse> content, PageInfoGql pageInfo, int totalElements) {}