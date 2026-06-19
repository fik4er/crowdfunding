package ru.pcb.crowdfunding.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.InputArgument;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.PagedResponse;
import ru.pcb.crowdfunding.dto.UserResponse;
import ru.pcb.crowdfunding.graphql.types.CampaignConnectionGql;
import ru.pcb.crowdfunding.graphql.types.PageInfoGql;
import ru.pcb.crowdfunding.service.CampaignService;
import ru.pcb.crowdfunding.service.PaginationValidator;

@DgsComponent
public class UserCampaignsDataFetcher {
    private final CampaignService campaignService;

    public UserCampaignsDataFetcher(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @DgsData(parentType = "User", field = "campaigns")
    public CampaignConnectionGql resolveCampaigns(
            DgsDataFetchingEnvironment dfe,
            @InputArgument Integer page,
            @InputArgument Integer size
    ) {
        UserResponse author = dfe.getSource();

        int requestedPage = page != null ? page : 0;
        int requestedSize = size != null ? size : PaginationValidator.DEFAULT_PAGE_SIZE;
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(requestedPage, requestedSize);

        PagedResponse<CampaignResponse> paged = campaignService.findAllByAuthorId(
                author.getId(),
                pageRequest.page(),
                pageRequest.size()
        );

        return new CampaignConnectionGql(
                paged.content(),
                new PageInfoGql(
                        paged.pageNumber(),
                        paged.pageSize(),
                        paged.totalPages(),
                        paged.last()
                ),
                (int) paged.totalElements()
        );
    }
}