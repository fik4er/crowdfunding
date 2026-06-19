package ru.pcb.enrichment.listener;

import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.pcb.enrichment.config.RabbitMQConfig;
import ru.pcb.enrichment.publisher.EnrichmentEventPublisher;
import ru.pcb.events.config.RabbitConfigConstants;
import ru.pcb.events.model.CampaignEnrichedEvent;
import ru.pcb.grpc.EstimateRequest;
import ru.pcb.grpc.EstimateResponse;
import ru.pcb.grpc.PcbAnalyticsGrpc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class CampaignStatusChangedListener {

    private static final Logger log = LoggerFactory.getLogger(CampaignStatusChangedListener.class);
    private static final String REQUIRED_STATUS = "SENT_TO_FACTORY";

    private final JsonMapper jsonMapper;
    private final PcbAnalyticsGrpc.PcbAnalyticsBlockingStub analyticsStub;
    private final EnrichmentEventPublisher eventPublisher;

    public CampaignStatusChangedListener(
            JsonMapper jsonMapper,
            PcbAnalyticsGrpc.PcbAnalyticsBlockingStub analyticsStub,
            EnrichmentEventPublisher eventPublisher
    ) {
        this.jsonMapper = jsonMapper;
        this.analyticsStub = analyticsStub;
        this.eventPublisher = eventPublisher;
    }

    @RabbitListener(
            queues = RabbitMQConfig.ENRICHMENT_QUEUE,
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleCampaignStatusChanged(Message message) throws IOException {
        JsonNode root = jsonMapper.readTree(message.getBody());

        JsonNode metadataNode = requiredObject(root, "metadata");
        JsonNode payloadNode = requiredObject(root, "payload");

        String eventType = requiredText(metadataNode, "eventType");

        if (!RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED.equals(eventType)) {
            log.debug("Событие проигнорировано: eventType={}", eventType);
            return;
        }

        String newStatus = requiredText(payloadNode, "newStatus", "new_status");

        if (!REQUIRED_STATUS.equals(newStatus)) {
            log.debug("Событие campaign.status.changed проигнорировано: newStatus={}", newStatus);
            return;
        }

        long campaignId = requiredLong(payloadNode, "campaignId", "campaign_id");
        int targetQuantity = requiredInt(payloadNode, "targetQuantity", "target_quantity");
        int currentQuantity = requiredInt(payloadNode, "currentQuantity", "current_quantity");
        String gerberUrl = optionalText(payloadNode, "gerberUrl", "gerber_url");

        EstimateRequest grpcRequest = EstimateRequest.newBuilder()
                .setCampaignId(campaignId)
                .setTargetQuantity(targetQuantity)
                .setCurrentQuantity(currentQuantity)
                .setGerberUrl(gerberUrl)
                .build();

        EstimateResponse grpcResponse;

        try {
            grpcResponse = analyticsStub
                    .withDeadlineAfter(5, TimeUnit.SECONDS)
                    .estimateProduction(grpcRequest);
        } catch (StatusRuntimeException exception) {
            log.error(
                    "Ошибка gRPC-вызова EstimateProduction: campaignId={}, status={}",
                    campaignId,
                    exception.getStatus(),
                    exception
            );
            throw exception;
        }

        CampaignEnrichedEvent enrichedEvent = new CampaignEnrichedEvent(
                grpcResponse.getCampaignId(),
                targetQuantity,
                currentQuantity,
                gerberUrl,
                grpcResponse.getEstimatedProductionDays(),
                grpcResponse.getComplexityLevel()
        );

        eventPublisher.publish(enrichedEvent);

        log.info(
                "Кампания обогащена аналитикой производства: campaignId={}, days={}, complexity={}",
                grpcResponse.getCampaignId(),
                grpcResponse.getEstimatedProductionDays(),
                grpcResponse.getComplexityLevel()
        );
    }

    private JsonNode requiredObject(JsonNode node, String fieldName) {
        JsonNode value = node.get(fieldName);

        if (value == null || value.isNull() || !value.isObject()) {
            throw new IllegalArgumentException("AMQP-сообщение не содержит обязательный объект: " + fieldName);
        }

        return value;
    }

    private String requiredText(JsonNode node, String... fieldNames) {
        JsonNode value = findFirst(node, fieldNames);

        if (!value.isTextual()) {
            throw new IllegalArgumentException("Поле должно быть строкой: " + String.join("/", fieldNames));
        }

        return value.asText();
    }

    private String optionalText(JsonNode node, String... fieldNames) {
        JsonNode value = findFirstOrNull(node, fieldNames);

        if (value == null || value.isNull()) {
            return "";
        }

        return value.asText();
    }

    private long requiredLong(JsonNode node, String... fieldNames) {
        JsonNode value = findFirst(node, fieldNames);
        return value.asLong();
    }

    private int requiredInt(JsonNode node, String... fieldNames) {
        JsonNode value = findFirst(node, fieldNames);
        return value.asInt();
    }

    private JsonNode findFirst(JsonNode node, String... fieldNames) {
        JsonNode value = findFirstOrNull(node, fieldNames);

        if (value == null || value.isNull()) {
            throw new IllegalArgumentException("AMQP-сообщение не содержит обязательное поле: " + String.join("/", fieldNames));
        }

        return value;
    }

    private JsonNode findFirstOrNull(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            JsonNode value = node.get(fieldName);

            if (value != null && !value.isNull()) {
                return value;
            }
        }

        return null;
    }
}