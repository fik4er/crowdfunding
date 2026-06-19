package ru.pcb.audit.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.pcb.audit.config.RabbitMQConfig;
import ru.pcb.audit.model.AuditEntry;
import ru.pcb.audit.storage.AuditStorage;
import ru.pcb.events.core.EventEnvelope;
import ru.pcb.events.core.EventMetadata;
import ru.pcb.events.model.CampaignCreatedEvent;
import ru.pcb.events.model.CampaignEnrichedEvent;
import ru.pcb.events.model.CampaignStatusChangedEvent;
import ru.pcb.events.model.PaymentReceivedEvent;
import ru.pcb.events.model.PcbEvent;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditEventListener {
    private final AuditStorage storage;
    private final JsonMapper jsonMapper;

    @RabbitListener(
            queues = RabbitMQConfig.AUDIT_QUEUE,
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleEvent(Message message) {
        JsonNode root = jsonMapper.readTree(message.getBody());

        JsonNode metadataNode = root.get("metadata");
        JsonNode payloadNode = root.get("payload");

        if (metadataNode == null || metadataNode.isNull()) {
            throw new IllegalArgumentException("AMQP-сообщение не содержит обязательный блок metadata");
        }

        if (payloadNode == null || payloadNode.isNull()) {
            throw new IllegalArgumentException("AMQP-сообщение не содержит обязательный блок payload");
        }

        EventMetadata metadata = jsonMapper.treeToValue(metadataNode, EventMetadata.class);
        String eventId = metadata.eventId().toString();

        PcbEvent payload = switch (metadata.eventType()) {
            case "campaign.created" -> jsonMapper.treeToValue(payloadNode, CampaignCreatedEvent.class);
            case "payment.received" -> jsonMapper.treeToValue(payloadNode, PaymentReceivedEvent.class);
            case "campaign.status.changed" -> jsonMapper.treeToValue(payloadNode, CampaignStatusChangedEvent.class);
            case "campaign.enriched" -> jsonMapper.treeToValue(payloadNode, CampaignEnrichedEvent.class);
            default -> throw new IllegalArgumentException(
                    "Неизвестный тип события для аудита: " + metadata.eventType()
            );
        };

        String description = switch (payload) {
            case CampaignCreatedEvent event -> "Создан сбор: campaignId=%d, title=%s, gerberUrl=%s"
                    .formatted(event.campaignId(), event.title(), event.gerberUrl());
            case PaymentReceivedEvent event -> "Получен платёж: paymentId=%d, participantId=%d, amount=%s"
                    .formatted(event.paymentId(), event.participantId(), event.amount());
            case CampaignStatusChangedEvent event -> "Изменён статус сбора: campaignId=%d, oldStatus=%s, newStatus=%s"
                    .formatted(event.campaignId(), event.oldStatus(), event.newStatus());
            case CampaignEnrichedEvent event -> "Расчёт производства готов: campaignId=%d, days=%d, complexity=%s"
                    .formatted(event.campaignId(), event.estimatedProductionDays(), event.complexityLevel());
            default -> throw new IllegalArgumentException(
                    "Неизвестный тип события для аудита: " + metadata.eventType()
            );
        };

        EventEnvelope<PcbEvent> envelope = new EventEnvelope<>(metadata, payload);

        log.info("Аудит-сервис обработал событие: eventId={}, type={}, description={}",
                metadata.eventId(),
                metadata.eventType(),
                description);

        boolean saved = storage.saveIfNotProcessed(
                eventId,
                new AuditEntry(null, Instant.now(), envelope)
        );

        if (!saved) {
            log.warn("Дубликат события проигнорирован: eventId={}, type={}",
                    eventId,
                    metadata.eventType());
        }
    }
}