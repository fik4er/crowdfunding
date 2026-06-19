package ru.pcb.crowdfunding.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import ru.pcb.crowdfunding.dto.PaymentRequest;
import ru.pcb.crowdfunding.dto.PaymentResponse;
import ru.pcb.crowdfunding.endpoints.PaymentApi;
import ru.pcb.crowdfunding.service.PaymentService;

@RestController
@RequiredArgsConstructor
public class PaymentController implements PaymentApi {
    private final PaymentService paymentService;

    @Override
    public PaymentResponse pay(PaymentRequest request) {
        return paymentService.makePayment(request);
    }
}