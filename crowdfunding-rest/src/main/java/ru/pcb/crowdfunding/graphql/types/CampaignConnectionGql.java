package ru.pcb.crowdfunding.graphql.types;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import java.util.List;
public record CampaignConnectionGql(List<CampaignResponse> content, PageInfoGql pageInfo, int totalElements) {}