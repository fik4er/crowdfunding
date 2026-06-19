package ru.pcb.events.config;

public final class RabbitConfigConstants {

    public static final String PCB_EXCHANGE = "pcb.events.exchange";
    public static final String PCB_DLX = "pcb.events.exchange.dlx";

    public static final String AUDIT_QUEUE = "pcb.audit.queue";

    public static final String RK_CAMPAIGN_CREATED = "campaign.created";
    public static final String RK_PAYMENT_RECEIVED = "payment.received";
    public static final String RK_CAMPAIGN_STATUS_CHANGED = "campaign.status.changed";
    public static final String RK_CAMPAIGN_ENRICHED = "campaign.enriched";

    private RabbitConfigConstants() {
    }
}