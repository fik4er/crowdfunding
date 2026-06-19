package ru.pcb.events.core;

import java.time.Instant;
import java.util.UUID;

public record EventMetadata(
        UUID eventId,
        Instant timestamp,
        String source,
        String eventType
) {}