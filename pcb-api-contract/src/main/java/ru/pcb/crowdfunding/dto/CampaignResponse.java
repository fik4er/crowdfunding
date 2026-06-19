package ru.pcb.crowdfunding.dto;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import java.math.BigDecimal;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "campaigns", itemRelation = "campaign")
@Schema(description = "Информация о сборе на плату")
public class CampaignResponse extends RepresentationModel<CampaignResponse> {
    private final Long id;
    private final String title;
    private final String description;
    private final Integer targetQuantity;
    private final Integer currentQuantity;
    private final BigDecimal pricePerUnit;
    private final String status;
    private final String gerberUrl;
    private final UserResponse author;
}