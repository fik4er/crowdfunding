package ru.pcb.crowdfunding.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import ru.pcb.crowdfunding.dto.CampaignRequest;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.PagedResponse;
import ru.pcb.crowdfunding.dto.PatchCampaignRequest;
import ru.pcb.crowdfunding.graphql.types.CampaignConnectionGql;
import ru.pcb.crowdfunding.graphql.types.CampaignFilterGql;
import ru.pcb.crowdfunding.graphql.types.CreateCampaignInputGql;
import ru.pcb.crowdfunding.graphql.types.PageInfoGql;
import ru.pcb.crowdfunding.graphql.types.UpdateCampaignInputGql;
import ru.pcb.crowdfunding.service.CampaignService;
import ru.pcb.crowdfunding.service.CampaignStatus;
import ru.pcb.crowdfunding.service.PaginationValidator;

import java.math.BigDecimal;

@DgsComponent
public class CampaignDataFetcher {
    private final CampaignService campaignService;

    public CampaignDataFetcher(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @DgsQuery
    public CampaignResponse campaign(@InputArgument String id) {
        return campaignService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public CampaignConnectionGql campaigns(
            @InputArgument CampaignFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size
    ) {
        int requestedPage = page != null ? page : 0;
        int requestedSize = size != null ? size : PaginationValidator.DEFAULT_PAGE_SIZE;
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(requestedPage, requestedSize);

        String status = null;
        String title = null;

        if (filter != null) {
            status = filter.status() != null ? CampaignStatus.normalize(filter.status()) : null;
            title = filter.titleSearch();
        }

        PagedResponse<CampaignResponse> paged = campaignService.findAll(
                status,
                title,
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

    @DgsMutation
    public CampaignResponse createCampaign(@InputArgument CreateCampaignInputGql input) {
        return campaignService.create(new CampaignRequest(
                input.title(),
                input.description(),
                input.targetQuantity(),
                toBigDecimal(input.pricePerUnit()),
                input.gerberUrl(),
                Long.parseLong(input.authorId())
        ));
    }

    @DgsMutation
    public CampaignResponse updateCampaign(@InputArgument String id, @InputArgument UpdateCampaignInputGql input) {
        long campaignId = Long.parseLong(id);
        String normalizedStatus = input.status() != null ? CampaignStatus.normalize(input.status()) : null;

        campaignService.patch(campaignId, new PatchCampaignRequest(
                input.title(),
                input.description(),
                input.targetQuantity(),
                toBigDecimal(input.pricePerUnit()),
                normalizedStatus,
                input.gerberUrl()
        ));

        return campaignService.findById(campaignId);
    }

    @DgsMutation
    public boolean deleteCampaign(@InputArgument String id) {
        campaignService.delete(Long.parseLong(id));
        return true;
    }

    private BigDecimal toBigDecimal(Double value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }
}