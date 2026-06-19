package ru.pcb.enrichment.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.amqp.autoconfigure.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.pcb.events.config.RabbitConfigConstants;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

    public static final String ENRICHMENT_QUEUE = "q.enrichment.campaign-status-changed";
    public static final String ENRICHMENT_DLQ = "q.enrichment.campaign-status-changed.dlq";

    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapper.builder()
                .findAndAddModules()
                .build();
    }

    @Bean
    public TopicExchange pcbExchange() {
        return new TopicExchange(RabbitConfigConstants.PCB_EXCHANGE);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(RabbitConfigConstants.PCB_DLX);
    }

    @Bean
    public Queue enrichmentQueue() {
        return QueueBuilder
                .durable(ENRICHMENT_QUEUE)
                .deadLetterExchange(RabbitConfigConstants.PCB_DLX)
                .deadLetterRoutingKey(ENRICHMENT_DLQ)
                .build();
    }

    @Bean
    public Queue enrichmentDeadLetterQueue() {
        return QueueBuilder
                .durable(ENRICHMENT_DLQ)
                .build();
    }

    @Bean
    public Binding enrichmentBinding() {
        return BindingBuilder
                .bind(enrichmentQueue())
                .to(pcbExchange())
                .with(RabbitConfigConstants.RK_CAMPAIGN_STATUS_CHANGED);
    }

    @Bean
    public Binding enrichmentDeadLetterBinding() {
        return BindingBuilder
                .bind(enrichmentDeadLetterQueue())
                .to(deadLetterExchange())
                .with(ENRICHMENT_DLQ);
    }

    @Bean
    public MessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            MessageConverter jsonMessageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}