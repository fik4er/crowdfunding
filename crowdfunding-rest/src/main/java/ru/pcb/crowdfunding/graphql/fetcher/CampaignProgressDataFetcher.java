package ru.pcb.crowdfunding.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import ru.pcb.crowdfunding.dto.CampaignResponse;

@DgsComponent
public class CampaignProgressDataFetcher {

    @DgsData(parentType = "Campaign", field = "fundingProgress")
    public Double fundingProgress(DgsDataFetchingEnvironment dfe) {
        CampaignResponse campaign = dfe.getSource();

        Integer currentQuantity = campaign.getCurrentQuantity();
        Integer targetQuantity = campaign.getTargetQuantity();

        if (currentQuantity == null || targetQuantity == null || targetQuantity == 0) {
            return 0.0;
        }

        return (currentQuantity * 100.0) / targetQuantity;
    }
}