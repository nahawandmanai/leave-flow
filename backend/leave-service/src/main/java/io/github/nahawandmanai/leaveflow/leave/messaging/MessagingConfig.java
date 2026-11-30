package io.github.nahawandmanai.leaveflow.leave.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {

    /** Topic exchange shared by all services interested in leave events. */
    public static final String EXCHANGE = "leave.events";
    public static final String ROUTING_KEY_SUBMITTED = "leave.submitted";
    public static final String ROUTING_KEY_DECIDED = "leave.decided";

    @Bean
    TopicExchange leaveEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    /** Sends messages as JSON, using Spring Boot's ObjectMapper (ISO dates). */
    @Bean
    MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
