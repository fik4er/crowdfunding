package ru.pcb.audit.model;
import ru.pcb.events.core.EventEnvelope;
import ru.pcb.events.model.PcbEvent;
import java.time.Instant;

public record AuditEntry(Long id, Instant receivedAt, EventEnvelope<PcbEvent> event) {}