package ru.pcb.grpc.analytics.server.service;

import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Component;
import ru.pcb.grpc.PcbAnalyticsGrpc;
import ru.pcb.grpc.EstimateRequest;
import ru.pcb.grpc.EstimateResponse;

@Component
public class PcbAnalyticsServiceImpl extends PcbAnalyticsGrpc.PcbAnalyticsImplBase {

    @Override
    public void estimateProduction(EstimateRequest request,
                                   StreamObserver<EstimateResponse> responseObserver) {

        int target = request.getTargetQuantity();
        int current = request.getCurrentQuantity();

        int baseDays = 7;

        int remaining = Math.max(target - current, 0);
        int extraDays = remaining / 10;

        int totalDays = baseDays + extraDays;

        String complexity =
                target > 100 ? "HIGH"
                        : target > 50 ? "MEDIUM"
                        : "LOW";

        EstimateResponse response = EstimateResponse.newBuilder()
                .setCampaignId(request.getCampaignId())
                .setEstimatedProductionDays(totalDays)
                .setComplexityLevel(complexity)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}