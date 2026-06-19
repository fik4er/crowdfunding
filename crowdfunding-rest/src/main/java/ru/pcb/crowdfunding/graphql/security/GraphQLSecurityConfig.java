package ru.pcb.crowdfunding.graphql.security;

import graphql.analysis.MaxQueryComplexityInstrumentation;
import graphql.analysis.MaxQueryDepthInstrumentation;
import graphql.execution.instrumentation.Instrumentation;
import graphql.execution.instrumentation.tracing.TracingInstrumentation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class GraphQLSecurityConfig {

    @Bean
    public Instrumentation maxQueryDepth() {
        return new MaxQueryDepthInstrumentation(20);
    }

    @Bean
    public Instrumentation maxQueryComplexity() {
        return new MaxQueryComplexityInstrumentation(200);
    }

    @Bean
    @Profile("dev")
    public Instrumentation tracingInstrumentation() {
        return new TracingInstrumentation();
    }
}