package ru.pcb.enrichment.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.pcb.grpc.PcbAnalyticsGrpc;

import java.util.concurrent.TimeUnit;

@Configuration
public class GrpcClientConfig {

    private ManagedChannel channel;

    @Bean
    public ManagedChannel pcbAnalyticsManagedChannel(
            @Value("${grpc.client.analytics.host:localhost}") String host,
            @Value("${grpc.client.analytics.port:9090}") int port
    ) {
        this.channel = ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();

        return this.channel;
    }

    @Bean
    public PcbAnalyticsGrpc.PcbAnalyticsBlockingStub pcbAnalyticsBlockingStub(
            ManagedChannel pcbAnalyticsManagedChannel
    ) {
        return PcbAnalyticsGrpc.newBlockingStub(pcbAnalyticsManagedChannel);
    }

    @PreDestroy
    public void shutdown() throws InterruptedException {
        if (channel != null && !channel.isShutdown()) {
            channel.shutdown();

            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        }
    }
}