package ru.pcb.audit.storage;

import org.springframework.stereotype.Component;
import ru.pcb.audit.model.AuditEntry;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AuditStorage {
    private final List<AuditEntry> entries = new CopyOnWriteArrayList<>();
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public void save(AuditEntry entry) {
        entries.add(new AuditEntry(idGenerator.getAndIncrement(), entry.receivedAt(), entry.event()));
    }

    public synchronized boolean saveIfNotProcessed(String eventId, AuditEntry entry) {
        if (processedEventIds.contains(eventId)) {
            return false;
        }

        save(entry);
        processedEventIds.add(eventId);

        return true;
    }

    public boolean isDuplicate(String eventId) {
        return processedEventIds.contains(eventId);
    }

    public List<AuditEntry> findAll() {
        return List.copyOf(entries);
    }
}