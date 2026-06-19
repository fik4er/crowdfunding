package ru.pcb.crowdfunding.service;

import ru.pcb.crowdfunding.exception.BusinessRuleViolationException;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public enum CampaignStatus {
    WAITING,
    SENT_TO_FACTORY;

    public static String initial() {
        return WAITING.name();
    }

    public static String sentToFactory() {
        return SENT_TO_FACTORY.name();
    }

    public static boolean isSentToFactory(String status) {
        return SENT_TO_FACTORY.name().equalsIgnoreCase(status);
    }

    public static String normalize(String status) {
        if (status == null || status.isBlank()) {
            throw new BusinessRuleViolationException(
                    "Статус кампании обязателен. Допустимые статусы: " + allowedStatuses()
            );
        }

        String normalized = status.trim().toUpperCase(Locale.ROOT);

        try {
            return CampaignStatus.valueOf(normalized).name();
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleViolationException(
                    "Недопустимый статус кампании '%s'. Допустимые статусы: %s"
                            .formatted(status, allowedStatuses())
            );
        }
    }

    public static String allowedStatuses() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
    }
}
