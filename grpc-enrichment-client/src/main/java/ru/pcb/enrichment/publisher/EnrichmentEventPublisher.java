package ru.pcb.enrichment.publisher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import ru.pcb.events.config.RabbitConfigConstants;
import ru.pcb.events.core.EventEnvelope;
import ru.pcb.events.core.EventMetadata;
import ru.pcb.events.model.CampaignEnrichedEvent;
import ru.pcb.events.model.PcbEvent;

import java.time.Instant;
import java.util.UUID;

@Component
public class EnrichmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EnrichmentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public EnrichmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(CampaignEnrichedEvent event) {
        EventMetadata metadata = new EventMetadata(
                UUID.randomUUID(),
                Instant.now(),
                "grpc-enrichment-client",
                RabbitConfigConstants.RK_CAMPAIGN_ENRICHED
        );

        EventEnvelope<PcbEvent> envelope = new EventEnvelope<>(metadata, event);

        rabbitTemplate.convertAndSend(
                RabbitConfigConstants.PCB_EXCHANGE,
                RabbitConfigConstants.RK_CAMPAIGN_ENRICHED,
                envelope
        );

        log.info(
                "Опубликовано событие обогащения: campaignId={}, routingKey={}",
                event.campaignId(),
                RabbitConfigConstants.RK_CAMPAIGN_ENRICHED
        );
    }
}