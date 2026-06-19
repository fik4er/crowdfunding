package ru.pcb.crowdfunding.service;

import ru.pcb.crowdfunding.exception.InvalidPageRequestException;

public final class PaginationValidator {
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 50;

    private PaginationValidator() {
    }

    public static ValidatedPageRequest validate(int page, int size) {
        if (page < 0) {
            throw new InvalidPageRequestException(
                    "Параметр page должен быть больше или равен 0"
            );
        }

        if (size < 1) {
            throw new InvalidPageRequestException(
                    "Параметр size должен быть больше или равен 1"
            );
        }

        if (size > MAX_PAGE_SIZE) {
            throw new InvalidPageRequestException(
                    "Параметр size не должен превышать %d".formatted(MAX_PAGE_SIZE)
            );
        }

        return new ValidatedPageRequest(page, size);
    }

    public record ValidatedPageRequest(int page, int size) {
    }
}
