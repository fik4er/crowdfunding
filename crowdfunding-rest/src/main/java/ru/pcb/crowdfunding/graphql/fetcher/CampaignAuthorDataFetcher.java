package ru.pcb.crowdfunding.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.UserResponse;

@DgsComponent
public class CampaignAuthorDataFetcher {

    @DgsData(parentType = "Campaign", field = "author")
    public UserResponse resolveAuthor(DgsDataFetchingEnvironment dfe) {
        CampaignResponse campaign = dfe.getSource();
        return campaign.getAuthor(); // В DTO автор уже вложен, просто возвращаем его
    }
}