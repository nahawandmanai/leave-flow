package io.github.nahawandmanai.leaveflow.leave.messaging;

/** Abstraction over the message broker, so the domain logic can be unit tested without RabbitMQ. */
public interface LeaveEventPublisher {

    void publish(LeaveEvent event);
}
