package ru.pcb.events.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = CampaignCreatedEvent.class, name = "CampaignCreatedEvent"),
        @JsonSubTypes.Type(value = PaymentReceivedEvent.class, name = "PaymentReceivedEvent"),
        @JsonSubTypes.Type(value = CampaignStatusChangedEvent.class, name = "CampaignStatusChangedEvent"),
        @JsonSubTypes.Type(value = CampaignEnrichedEvent.class, name = "CampaignEnrichedEvent")
})
public sealed interface PcbEvent permits
        CampaignCreatedEvent,
        PaymentReceivedEvent,
        CampaignStatusChangedEvent,
        CampaignEnrichedEvent {
}