package ru.pcb.crowdfunding.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import ru.pcb.events.config.RabbitConfigConstants;
import ru.pcb.events.core.EventEnvelope;
import ru.pcb.events.core.EventMetadata;
import ru.pcb.events.model.PcbEvent;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PcbEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    public void publish(PcbEvent event, String routingKey) {
        EventMetadata metadata = new EventMetadata(
                UUID.randomUUID(),
                Instant.now(),
                "crowdfunding-rest",
                routingKey
        );
        EventEnvelope<PcbEvent> envelope = new EventEnvelope<>(metadata, event);

        rabbitTemplate.convertAndSend(RabbitConfigConstants.PCB_EXCHANGE, routingKey, envelope);
        log.info("Опубликовано событие: {} с ключом {}", event.getClass().getSimpleName(), routingKey);
    }
}