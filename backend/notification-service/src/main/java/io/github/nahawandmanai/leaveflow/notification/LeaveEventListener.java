package io.github.nahawandmanai.leaveflow.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class LeaveEventListener {

    private static final Logger log = LoggerFactory.getLogger(LeaveEventListener.class);

    private final NotificationStore store;

    public LeaveEventListener(NotificationStore store) {
        this.store = store;
    }

    @RabbitListener(queues = MessagingConfig.QUEUE)
    public void onLeaveEvent(LeaveEvent event) {
        String message = NotificationMessages.forEvent(event);
        log.info("Notification for leave request {}: {}", event.leaveId(), message);
        store.add(new Notification(UUID.randomUUID().toString(), message, Instant.now()));
    }
}
