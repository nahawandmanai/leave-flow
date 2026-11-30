package io.github.nahawandmanai.leaveflow.leave.messaging;

import io.github.nahawandmanai.leaveflow.leave.domain.LeaveStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitLeaveEventPublisher implements LeaveEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitLeaveEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public RabbitLeaveEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(LeaveEvent event) {
        String routingKey = event.status() == LeaveStatus.PENDING
                ? MessagingConfig.ROUTING_KEY_SUBMITTED
                : MessagingConfig.ROUTING_KEY_DECIDED;
        rabbitTemplate.convertAndSend(MessagingConfig.EXCHANGE, routingKey, event);
        log.info("Published {} for leave request {}", routingKey, event.leaveId());
    }
}
