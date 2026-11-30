package io.github.nahawandmanai.leaveflow.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topology owned by the notification service:
 * leave.events (topic) --"leave.#"--> notification.leave-events (queue)
 * Messages that still fail after the listener retries go to a dead-letter queue instead of being lost.
 */
@Configuration
public class MessagingConfig {

    public static final String EXCHANGE = "leave.events";
    public static final String QUEUE = "notification.leave-events";
    public static final String DEAD_LETTER_EXCHANGE = "leave.events.dlx";
    public static final String DEAD_LETTER_QUEUE = "notification.leave-events.dlq";

    @Bean
    TopicExchange leaveEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    Queue leaveEventsQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(DEAD_LETTER_QUEUE)
                .build();
    }

    @Bean
    Binding leaveEventsBinding(Queue leaveEventsQueue, TopicExchange leaveEventsExchange) {
        return BindingBuilder.bind(leaveEventsQueue).to(leaveEventsExchange).with("leave.#");
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue deadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(DEAD_LETTER_QUEUE);
    }

    /**
     * Reads JSON into the listener's parameter type (this service's own LeaveEvent),
     * ignoring the producer's Java class name in the message headers.
     */
    @Bean
    MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
