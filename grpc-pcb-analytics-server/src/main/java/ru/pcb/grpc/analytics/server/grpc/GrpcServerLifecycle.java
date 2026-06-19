package ru.pcb.grpc.analytics.server.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import ru.pcb.grpc.analytics.server.service.PcbAnalyticsServiceImpl;

import java.util.concurrent.TimeUnit;

@Component
public class GrpcServerLifecycle implements SmartLifecycle {

    private final PcbAnalyticsServiceImpl analyticsService;
    private Server server;
    private volatile boolean running = false;

    public GrpcServerLifecycle(PcbAnalyticsServiceImpl analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Value("${grpc.server.port:9090}")
    private int grpcPort;

    @Override
    public void start() {
        try {
            server = ServerBuilder
                    .forPort(grpcPort)
                    .addService(analyticsService)
                    .build()
                    .start();

            running = true;

        } catch (Exception e) {
            throw new IllegalStateException("Failed to start gRPC server", e);
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            server.shutdown();

            try {
                if (!server.awaitTermination(10, TimeUnit.SECONDS)) {
                    server.shutdownNow();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                server.shutdownNow();
            }
        }

        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }
}