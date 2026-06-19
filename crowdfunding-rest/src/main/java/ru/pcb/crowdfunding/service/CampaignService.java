package ru.pcb.crowdfunding.service;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import ru.pcb.crowdfunding.dto.CampaignRequest;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.CampaignSummaryResponse;
import ru.pcb.crowdfunding.dto.PagedResponse;
import ru.pcb.crowdfunding.dto.ParticipantResponse;
import ru.pcb.crowdfunding.dto.PatchCampaignRequest;
import ru.pcb.crowdfunding.dto.UserResponse;
import ru.pcb.crowdfunding.dto.UpdateCampaignRequest;
import ru.pcb.crowdfunding.exception.BusinessRuleViolationException;
import ru.pcb.crowdfunding.exception.CampaignAlreadyExistsException;
import ru.pcb.crowdfunding.exception.ResourceNotFoundException;
import ru.pcb.crowdfunding.storage.InMemoryStorage;
import ru.pcb.events.config.RabbitConfigConstants;
import ru.pcb.events.model.CampaignCreatedEvent;
import ru.pcb.events.model.CampaignStatusChangedEvent;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class CampaignService {
    private final InMemoryStorage storage;
    private final UserService userService;
    private final PcbEventPublisher eventPublisher;

    public CampaignService(InMemoryStorage storage, @Lazy UserService userService, PcbEventPublisher eventPublisher) {
        this.storage = storage;
        this.userService = userService;
        this.eventPublisher = eventPublisher;
    }

    public PagedResponse<CampaignResponse> findAll(String status, int page, int size) {
        return findAll(status, null, page, size);
    }

    public PagedResponse<CampaignResponse> findAll(String status, String titleSearch, int page, int size) {
        Stream<CampaignResponse> stream = storage.campaigns.values().stream()
                .sorted(Comparator.comparingLong(CampaignResponse::getId));

        if (status != null) {
            String normalizedStatus = CampaignStatus.normalize(status);
            stream = stream.filter(campaign -> normalizedStatus.equals(campaign.getStatus()));
        }

        if (titleSearch != null && !titleSearch.isBlank()) {
            String normalizedTitleSearch = titleSearch.toLowerCase(Locale.ROOT);
            stream = stream.filter(campaign -> campaign.getTitle() != null
                    && campaign.getTitle().toLowerCase(Locale.ROOT).contains(normalizedTitleSearch));
        }

        return paginate(stream, page, size);
    }

    public PagedResponse<CampaignSummaryResponse> findAllSummary(int page, int size) {
        PagedResponse<CampaignResponse> paged = findAll(null, page, size);

        List<CampaignSummaryResponse> summaries = paged.content().stream()
                .map(this::toSummary)
                .toList();

        return new PagedResponse<>(
                summaries,
                paged.pageNumber(),
                paged.pageSize(),
                paged.totalElements(),
                paged.totalPages(),
                paged.last()
        );
    }

    public PagedResponse<CampaignResponse> searchByTitle(String title, int page, int size) {
        return findAll(null, title, page, size);
    }

    public CampaignResponse findById(Long id) {
        return Optional.ofNullable(storage.campaigns.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", id));
    }

    public CampaignResponse create(CampaignRequest request) {
        boolean exists = storage.campaigns.values().stream()
                .anyMatch(campaign -> campaign.getTitle().equals(request.title()));

        if (exists) {
            throw new CampaignAlreadyExistsException(request.title());
        }

        UserResponse author = userService.findById(request.authorId());
        long id = storage.campaignSequence.incrementAndGet();

        CampaignResponse campaign = CampaignResponse.builder()
                .id(id)
                .title(request.title())
                .description(request.description())
                .targetQuantity(request.targetQuantity())
                .currentQuantity(0)
                .pricePerUnit(request.pricePerUnit())
                .status(CampaignStatus.initial())
                .gerberUrl(request.gerberUrl())
                .author(author)
                .build();

        storage.campaigns.put(id, campaign);
        userService.recalculateCampaignsCount(request.authorId());

        eventPublisher.publish(
                new CampaignCreatedEvent(id, request.title(), request.gerberUrl()),
                RabbitConfigConstants.RK_CAMPAIGN_CREATED
        );

        return campaign;
    }

    public void delete(Long id) {
        synchronized (storage) {
            CampaignResponse campaign = findById(id);
            validateCampaignCanBeDeleted(campaign);

            storage.campaigns.remove(id);
            userService.recalculateCampaignsCount(campaign.getAuthor().getId());
        }
    }

    private void validateCampaignCanBeDeleted(CampaignResponse campaign) {
        boolean hasParticipants = storage.participants.values().stream()
                .anyMatch(participant -> campaign.getId().equals(participant.campaignId()));

        boolean hasPayments = storage.payments.values().stream()
                .anyMatch(payment -> {
                    ParticipantResponse participant = storage.participants.get(payment.participantId());
                    return participant != null && campaign.getId().equals(participant.campaignId());
                });

        if (hasParticipants || hasPayments) {
            throw new BusinessRuleViolationException(
                    "Нельзя удалить сбор id=%d: есть связанные участники или платежи"
                            .formatted(campaign.getId())
            );
        }
    }

    public void patch(Long id, PatchCampaignRequest request) {
        CampaignResponse existing = findById(id);
        String updatedStatus = request.status() != null
                ? CampaignStatus.normalize(request.status())
                : existing.getStatus();

        CampaignResponse updated = CampaignResponse.builder()
                .id(id)
                .title(request.title() != null ? request.title() : existing.getTitle())
                .description(request.description() != null ? request.description() : existing.getDescription())
                .targetQuantity(request.targetQuantity() != null ? request.targetQuantity() : existing.getTargetQuantity())
                .currentQuantity(existing.getCurrentQuantity())
                .pricePerUnit(request.pricePerUnit() != null ? request.pricePerUnit() : existing.getPricePerUnit())
                .status(updatedStatus)
                .gerberUrl(request.gerberUrl() != null ? request.gerberUrl() : existing.getGerberUrl())
                .author(existing.getAuthor())
                .build();

        storage.campaigns.put(id, updated);
        publishStatusChangedEventIfNeeded(existing, updated);
    }

    public CampaignResponse update(Long id, UpdateCampaignRequest request) {
        CampaignResponse existing = findById(id);
        String updatedStatus = CampaignStatus.normalize(request.status());

        CampaignResponse updated = CampaignResponse.builder()
                .id(id)
                .title(request.title())
                .description(request.description())
                .targetQuantity(request.targetQuantity())
                .currentQuantity(existing.getCurrentQuantity())
                .pricePerUnit(request.pricePerUnit())
                .status(updatedStatus)
                .gerberUrl(request.gerberUrl())
                .author(existing.getAuthor())
                .build();

        storage.campaigns.put(id, updated);
        publishStatusChangedEventIfNeeded(existing, updated);
        return updated;
    }

    private void publishStatusChangedEventIfNeeded(CampaignResponse previous, CampaignResponse updated) {
        if (previous.getStatus().equals(updated.getStatus())) {
            return;
        }

        eventPublisher.publish(
                new CampaignStatusChangedEvent(
                        updated.getId(),
                        previous.getStatus(),
                        updated.getStatus(),
                        updated.getTargetQuantity(),
                        updated.getCurrentQuantity(),
                        updated.getGerberUrl()
                ),
                RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED
        );
    }

    public PagedResponse<CampaignResponse> findAllByAuthorId(Long authorId, int page, int size) {
        Stream<CampaignResponse> stream = storage.campaigns.values().stream()
                .filter(campaign -> campaign.getAuthor().getId().equals(authorId))
                .sorted(Comparator.comparingLong(CampaignResponse::getId));

        return paginate(stream, page, size);
    }

    private CampaignSummaryResponse toSummary(CampaignResponse campaign) {
        return new CampaignSummaryResponse(
                campaign.getId(),
                campaign.getTitle(),
                campaign.getCurrentQuantity(),
                campaign.getTargetQuantity(),
                campaign.getStatus()
        );
    }

    private PagedResponse<CampaignResponse> paginate(Stream<CampaignResponse> stream, int page, int size) {
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(page, size);

        List<CampaignResponse> all = stream.toList();
        int total = all.size();
        int totalPages = (int) Math.ceil((double) total / pageRequest.size());
        long from = (long) pageRequest.page() * pageRequest.size();
        int to = (int) Math.min(from + pageRequest.size(), total);
        List<CampaignResponse> content = from >= total ? List.of() : all.subList((int) from, to);

        return new PagedResponse<>(
                content,
                pageRequest.page(),
                pageRequest.size(),
                total,
                totalPages,
                pageRequest.page() >= totalPages - 1
        );
    }
}