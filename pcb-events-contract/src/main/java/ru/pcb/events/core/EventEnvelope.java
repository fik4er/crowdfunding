package ru.pcb.events.core;

import ru.pcb.events.model.PcbEvent;

public record EventEnvelope<T extends PcbEvent>(
        EventMetadata metadata,
        T payload
) {}