package ru.pcb.audit.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.pcb.audit.model.AuditEntry;
import ru.pcb.audit.model.RevenueResponse;
import ru.pcb.audit.storage.AuditStorage;
import ru.pcb.events.model.PaymentReceivedEvent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {
    private static final BigDecimal PLATFORM_COMMISSION_RATE = new BigDecimal("0.05");
    private static final int MONEY_SCALE = 2;

    private final AuditStorage storage;

    @GetMapping
    public List<AuditEntry> getAuditLogs() {
        return storage.findAll();
    }

    @GetMapping("/revenue")
    public RevenueResponse getPlatformRevenue() {
        BigDecimal grossPaymentsTotal = storage.findAll().stream()
                .map(AuditEntry::event)
                .map(envelope -> envelope.payload())
                .filter(PaymentReceivedEvent.class::isInstance)
                .map(PaymentReceivedEvent.class::cast)
                .map(PaymentReceivedEvent::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        BigDecimal platformRevenue = grossPaymentsTotal
                .multiply(PLATFORM_COMMISSION_RATE)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new RevenueResponse(
                grossPaymentsTotal,
                platformRevenue,
                PLATFORM_COMMISSION_RATE
        );
    }
}