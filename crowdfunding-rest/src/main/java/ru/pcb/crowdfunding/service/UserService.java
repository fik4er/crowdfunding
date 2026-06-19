package ru.pcb.crowdfunding.service;
import ru.pcb.crowdfunding.dto.*;
import ru.pcb.crowdfunding.exception.BusinessRuleViolationException;
import ru.pcb.crowdfunding.exception.ResourceNotFoundException;
import ru.pcb.crowdfunding.storage.InMemoryStorage;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final InMemoryStorage storage;

    public UserService(InMemoryStorage storage) {
        this.storage = storage;
    }

    public UserResponse findById(Long id) {
        return Optional.ofNullable(storage.users.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public UserResponse create(UserRequest request) {
        long id = storage.userSequence.incrementAndGet();
        UserResponse user = UserResponse.builder()
                .id(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .shippingAddress(request.shippingAddress())
                .campaignsCount(0)
                .build();
        storage.users.put(id, user);
        return user;
    }

    public UserResponse patchUser(Long id, PatchUserRequest request) {
        UserResponse existing = findById(id);
        UserResponse updated = UserResponse.builder()
                .id(id)
                .firstName(request.firstName() != null ? request.firstName() : existing.getFirstName())
                .lastName(request.lastName() != null ? request.lastName() : existing.getLastName())
                .email(request.email() != null ? request.email() : existing.getEmail())
                .shippingAddress(request.shippingAddress() != null ? request.shippingAddress() : existing.getShippingAddress())
                .campaignsCount(existing.getCampaignsCount())
                .build();
        storage.users.put(id, updated);
        return updated;
    }

    // Задание 4: Динамический пересчет
    public void recalculateCampaignsCount(Long userId) {
        storage.users.compute(userId, (id, user) -> {
            if (user == null) {
                throw new ResourceNotFoundException("User", userId);
            }

            long count = storage.campaigns.values().stream()
                    .filter(c -> c.getAuthor() != null && c.getAuthor().getId().equals(userId))
                    .count();

            return UserResponse.builder()
                    .id(user.getId())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .shippingAddress(user.getShippingAddress())
                    .campaignsCount((int) count)
                    .build();
        });
    }

    public PagedResponse<UserResponse> findAll(int page, int size) {
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(page, size);

        List<UserResponse> all = storage.users.values().stream()
                .sorted(Comparator.comparingLong(UserResponse::getId))
                .toList();
        int total = all.size();
        int totalPages = (int) Math.ceil((double) total / pageRequest.size());
        long from = (long) pageRequest.page() * pageRequest.size();
        int to = (int) Math.min(from + pageRequest.size(), total);
        List<UserResponse> content = (from >= total) ? List.of() : all.subList((int) from, to);
        return new PagedResponse<>(
                content,
                pageRequest.page(),
                pageRequest.size(),
                total,
                totalPages,
                pageRequest.page() >= totalPages - 1
        );
    }
    public void delete(Long id) {
        synchronized (storage) {
            findById(id); // Проверка существования (бросит ResourceNotFoundException)
            validateUserCanBeDeleted(id);

            storage.users.remove(id);
        }
    }

    private void validateUserCanBeDeleted(Long userId) {
        boolean hasAuthoredCampaigns = storage.campaigns.values().stream()
                .anyMatch(campaign -> campaign.getAuthor() != null && campaign.getAuthor().getId().equals(userId));

        boolean hasParticipations = storage.participants.values().stream()
                .anyMatch(participant -> participant.user() != null && participant.user().getId().equals(userId));

        if (hasAuthoredCampaigns || hasParticipations) {
            throw new BusinessRuleViolationException(
                    "Нельзя удалить пользователя id=%d: %s"
                            .formatted(userId, deletionBlockReason(hasAuthoredCampaigns, hasParticipations))
            );
        }
    }

    private String deletionBlockReason(boolean hasAuthoredCampaigns, boolean hasParticipations) {
        if (hasAuthoredCampaigns && hasParticipations) {
            return "пользователь является автором кампаний и участником кампаний";
        }

        return hasAuthoredCampaigns
                ? "пользователь является автором кампаний"
                : "пользователь является участником кампаний";
    }
}
