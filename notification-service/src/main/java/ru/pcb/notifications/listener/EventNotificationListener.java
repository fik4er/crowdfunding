package ru.pcb.notifications.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.pcb.events.config.RabbitConfigConstants;
import ru.pcb.notifications.config.RabbitMQConfig;
import ru.pcb.notifications.websocket.NotificationWebSocketHandler;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EventNotificationListener.class);

    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    private final JsonMapper jsonMapper;
    private final NotificationWebSocketHandler webSocketHandler;

    public EventNotificationListener(
            JsonMapper jsonMapper,
            NotificationWebSocketHandler webSocketHandler
    ) {
        this.jsonMapper = jsonMapper;
        this.webSocketHandler = webSocketHandler;
    }

    @RabbitListener(
            queues = RabbitMQConfig.NOTIFICATIONS_QUEUE,
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleEvent(Message message) throws IOException {
        JsonNode root = jsonMapper.readTree(message.getBody());

        JsonNode metadataNode = requiredObject(root, "metadata");
        JsonNode payloadNode = requiredObject(root, "payload");

        String eventId = requiredText(metadataNode, "eventId", "event_id");
        String eventType = requiredText(metadataNode, "eventType", "event_type");
        String source = optionalText(metadataNode, "source");
        String eventTimestamp = optionalText(metadataNode, "timestamp");

        if (!processedEventIds.add(eventId)) {
            log.debug("Дубликат уведомления проигнорирован: eventId={}, eventType={}",
                    eventId,
                    eventType);
            return;
        }

        NotificationPayload payload = new NotificationPayload(
                "NOTIFICATION",
                eventId,
                eventType,
                buildTitle(eventType, payloadNode),
                buildDescription(eventType, payloadNode),
                resolveIcon(eventType),
                resolveLevel(eventType),
                source,
                eventTimestamp,
                Instant.now()
        );

        String json = jsonMapper.writeValueAsString(payload);

        webSocketHandler.broadcast(json);

        log.info("WebSocket-уведомление отправлено: eventId={}, eventType={}, activeConnections={}",
                eventId,
                eventType,
                webSocketHandler.activeConnections());
    }

    private String buildTitle(String eventType, JsonNode payloadNode) {
        return switch (eventType) {
            case RabbitConfigConstants.RK_CAMPAIGN_CREATED -> "Создан новый сбор";
            case RabbitConfigConstants.RK_PAYMENT_RECEIVED -> "Получен новый платёж";
            case RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED -> "Статус сбора изменён";
            case RabbitConfigConstants.RK_CAMPAIGN_ENRICHED -> "Расчёт производства готов";
            default -> "Новое событие";
        };
    }

    private String buildDescription(String eventType, JsonNode payloadNode) {
        return switch (eventType) {
            case RabbitConfigConstants.RK_CAMPAIGN_CREATED -> {
                long campaignId = optionalLong(payloadNode, "campaignId", "campaign_id");
                String title = optionalText(payloadNode, "title");
                yield title.isBlank()
                        ? "Создан сбор №%d.".formatted(campaignId)
                        : "Создан сбор №%d: %s.".formatted(campaignId, title);
            }
            case RabbitConfigConstants.RK_PAYMENT_RECEIVED -> {
                long paymentId = optionalLong(payloadNode, "paymentId", "payment_id");
                long participantId = optionalLong(payloadNode, "participantId", "participant_id");
                String amount = optionalText(payloadNode, "amount");
                yield "Платёж №%d от участника №%d успешно получен. Сумма: %s."
                        .formatted(paymentId, participantId, amount.isBlank() ? "не указана" : amount);
            }
            case RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED -> {
                long campaignId = optionalLong(payloadNode, "campaignId", "campaign_id");
                String oldStatus = optionalText(payloadNode, "oldStatus", "old_status");
                String newStatus = optionalText(payloadNode, "newStatus", "new_status");
                yield "Сбор №%d переведён из статуса %s в %s."
                        .formatted(campaignId, emptyToUnknown(oldStatus), emptyToUnknown(newStatus));
            }
            case RabbitConfigConstants.RK_CAMPAIGN_ENRICHED -> {
                long campaignId = optionalLong(payloadNode, "campaignId", "campaign_id");
                int productionDays = optionalInt(payloadNode, "estimatedProductionDays", "estimated_production_days");
                String complexity = optionalText(payloadNode, "complexityLevel", "complexity_level");
                yield "Для сбора №%d рассчитан срок производства: %d дней. Сложность: %s."
                        .formatted(campaignId, productionDays, emptyToUnknown(complexity));
            }
            default -> "Получено событие типа %s.".formatted(eventType);
        };
    }

    private String resolveIcon(String eventType) {
        return switch (eventType) {
            case RabbitConfigConstants.RK_CAMPAIGN_CREATED -> "🚀";
            case RabbitConfigConstants.RK_PAYMENT_RECEIVED -> "💳";
            case RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED -> "🔄";
            case RabbitConfigConstants.RK_CAMPAIGN_ENRICHED -> "🏭";
            default -> "🔔";
        };
    }

    private String resolveLevel(String eventType) {
        return switch (eventType) {
            case RabbitConfigConstants.RK_PAYMENT_RECEIVED,
                 RabbitConfigConstants.RK_CAMPAIGN_ENRICHED -> "success";
            case RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED -> "warning";
            default -> "info";
        };
    }

    private JsonNode requiredObject(JsonNode node, String fieldName) {
        JsonNode value = node.get(fieldName);

        if (value == null || value.isNull() || !value.isObject()) {
            throw new IllegalArgumentException("AMQP-сообщение не содержит обязательный объект: " + fieldName);
        }

        return value;
    }

    private String requiredText(JsonNode node, String... fieldNames) {
        JsonNode value = findFirstOrNull(node, fieldNames);

        if (value == null || value.isNull() || !value.isTextual()) {
            throw new IllegalArgumentException("AMQP-сообщение не содержит обязательную строку: "
                    + String.join("/", fieldNames));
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

    private long optionalLong(JsonNode node, String... fieldNames) {
        JsonNode value = findFirstOrNull(node, fieldNames);

        if (value == null || value.isNull()) {
            return 0L;
        }

        return value.asLong();
    }

    private int optionalInt(JsonNode node, String... fieldNames) {
        JsonNode value = findFirstOrNull(node, fieldNames);

        if (value == null || value.isNull()) {
            return 0;
        }

        return value.asInt();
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

    private String emptyToUnknown(String value) {
        return value == null || value.isBlank() ? "UNKNOWN" : value;
    }

    public record NotificationPayload(
            String type,
            String eventId,
            String eventType,
            String title,
            String description,
            String icon,
            String level,
            String source,
            String eventTimestamp,
            Instant receivedAt
    ) {
    }
}