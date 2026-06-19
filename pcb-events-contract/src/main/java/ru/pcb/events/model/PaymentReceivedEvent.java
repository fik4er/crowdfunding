package ru.pcb.events.model;
import java.math.BigDecimal;
public record PaymentReceivedEvent(Long paymentId, Long participantId, BigDecimal amount) implements PcbEvent {}