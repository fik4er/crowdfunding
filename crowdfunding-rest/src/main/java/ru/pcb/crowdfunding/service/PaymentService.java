package ru.pcb.crowdfunding.service;

import org.springframework.stereotype.Service;
import ru.pcb.crowdfunding.dto.CampaignResponse;
import ru.pcb.crowdfunding.dto.ParticipantResponse;
import ru.pcb.crowdfunding.dto.PaymentRequest;
import ru.pcb.crowdfunding.dto.PaymentResponse;
import ru.pcb.crowdfunding.exception.BusinessRuleViolationException;
import ru.pcb.crowdfunding.exception.ResourceNotFoundException;
import ru.pcb.crowdfunding.storage.InMemoryStorage;
import ru.pcb.events.config.RabbitConfigConstants;
import ru.pcb.events.model.CampaignStatusChangedEvent;
import ru.pcb.events.model.PaymentReceivedEvent;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class PaymentService {
    private final InMemoryStorage storage;
    private final ParticipantService participantService;
    private final CampaignService campaignService;
    private final PcbEventPublisher eventPublisher;

    public PaymentService(
            InMemoryStorage storage,
            ParticipantService participantService,
            CampaignService campaignService,
            PcbEventPublisher eventPublisher
    ) {
        this.storage = storage;
        this.participantService = participantService;
        this.campaignService = campaignService;
        this.eventPublisher = eventPublisher;
    }

    public PaymentResponse makePayment(PaymentRequest request) {
        PaymentOperationResult result;

        synchronized (storage) {
            ParticipantResponse participantBeforePayment = participantService.findById(request.participantId());
            CampaignResponse campaignBeforePayment = campaignService.findById(participantBeforePayment.campaignId());

            validateCampaignIsOpenForPayment(campaignBeforePayment);
            validatePaymentAmount(participantBeforePayment, request.amount());

            BigDecimal oldAmountPaid = participantBeforePayment.amountPaid();
            BigDecimal newAmountPaid = oldAmountPaid.add(request.amount());

            boolean wasFullyPaid = oldAmountPaid.compareTo(participantBeforePayment.amountDue()) >= 0;
            boolean becameFullyPaid = !wasFullyPaid
                    && newAmountPaid.compareTo(participantBeforePayment.amountDue()) >= 0;

            long paymentId = storage.paymentIdGenerator.getAndIncrement();

            PaymentResponse payment = PaymentResponse.builder()
                    .id(paymentId)
                    .participantId(participantBeforePayment.id())
                    .amount(request.amount())
                    .status("COMPLETED")
                    .createdAt(Instant.now())
                    .build();

            ParticipantResponse participantAfterPayment = ParticipantResponse.builder()
                    .id(participantBeforePayment.id())
                    .user(participantBeforePayment.user())
                    .campaignId(participantBeforePayment.campaignId())
                    .quantity(participantBeforePayment.quantity())
                    .amountDue(participantBeforePayment.amountDue())
                    .amountPaid(newAmountPaid)
                    .build();

            storage.participants.put(participantBeforePayment.id(), participantAfterPayment);

            CampaignStatusChange statusChange = null;

            if (becameFullyPaid) {
                statusChange = updateCampaignProgress(
                        participantBeforePayment.campaignId(),
                        participantBeforePayment.quantity()
                );
            }

            storage.payments.put(paymentId, payment);

            result = new PaymentOperationResult(payment, statusChange);
        }

        publishPaymentReceivedEvent(result.payment());

        if (result.statusChange() != null) {
            publishCampaignStatusChangedEvent(result.statusChange());
        }

        return result.payment();
    }

    private void validateCampaignIsOpenForPayment(CampaignResponse campaign) {
        if (CampaignStatus.isSentToFactory(campaign.getStatus())) {
            throw new BusinessRuleViolationException(
                    "Нельзя принять платёж по сбору id=%d: сбор уже отправлен на производство"
                            .formatted(campaign.getId())
            );
        }
    }

    private void validatePaymentAmount(ParticipantResponse participant, BigDecimal paymentAmount) {
        if (participant.amountPaid().compareTo(participant.amountDue()) >= 0) {
            throw new BusinessRuleViolationException(
                    "Платёж отклонён: участник id=%d уже полностью оплатил участие"
                            .formatted(participant.id())
            );
        }

        BigDecimal remainingAmount = participant.amountDue().subtract(participant.amountPaid());

        if (paymentAmount.compareTo(remainingAmount) > 0) {
            throw new BusinessRuleViolationException(
                    "Платёж отклонён: сумма платежа %s превышает остаток к оплате %s для участника id=%d"
                            .formatted(paymentAmount, remainingAmount, participant.id())
            );
        }
    }

    private CampaignStatusChange updateCampaignProgress(Long campaignId, int paidQuantity) {
        CampaignResponse campaign = storage.campaigns.get(campaignId);

        if (campaign == null) {
            throw new ResourceNotFoundException("Campaign", campaignId);
        }

        int newQuantity = campaign.getCurrentQuantity() + paidQuantity;
        String oldStatus = campaign.getStatus();
        String newStatus = oldStatus;

        boolean targetReached = newQuantity >= campaign.getTargetQuantity();
        boolean notAlreadySent = !CampaignStatus.isSentToFactory(oldStatus);

        if (targetReached && notAlreadySent) {
            newStatus = CampaignStatus.sentToFactory();
        }

        CampaignResponse updatedCampaign = CampaignResponse.builder()
                .id(campaign.getId())
                .title(campaign.getTitle())
                .description(campaign.getDescription())
                .targetQuantity(campaign.getTargetQuantity())
                .currentQuantity(newQuantity)
                .pricePerUnit(campaign.getPricePerUnit())
                .status(newStatus)
                .gerberUrl(campaign.getGerberUrl())
                .author(campaign.getAuthor())
                .build();

        storage.campaigns.put(campaignId, updatedCampaign);

        if (!oldStatus.equals(newStatus)) {
            return new CampaignStatusChange(
                    campaign.getId(),
                    oldStatus,
                    newStatus,
                    campaign.getTargetQuantity(),
                    newQuantity,
                    campaign.getGerberUrl()
            );
        }

        return null;
    }

    private void publishPaymentReceivedEvent(PaymentResponse payment) {
        eventPublisher.publish(
                new PaymentReceivedEvent(
                        payment.id(),
                        payment.participantId(),
                        payment.amount()
                ),
                RabbitConfigConstants.RK_PAYMENT_RECEIVED
        );
    }

    private void publishCampaignStatusChangedEvent(CampaignStatusChange change) {
        eventPublisher.publish(
                new CampaignStatusChangedEvent(
                        change.campaignId(),
                        change.oldStatus(),
                        change.newStatus(),
                        change.targetQuantity(),
                        change.currentQuantity(),
                        change.gerberUrl()
                ),
                RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED
        );
    }

    private record PaymentOperationResult(
            PaymentResponse payment,
            CampaignStatusChange statusChange
    ) {
    }

    private record CampaignStatusChange(
            Long campaignId,
            String oldStatus,
            String newStatus,
            Integer targetQuantity,
            Integer currentQuantity,
            String gerberUrl
    ) {
    }
}