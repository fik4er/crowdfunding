package ru.pcb.audit.model;

import java.math.BigDecimal;

public record RevenueResponse(
        BigDecimal grossPaymentsTotal,
        BigDecimal platformRevenue,
        BigDecimal commissionRate
) {
}