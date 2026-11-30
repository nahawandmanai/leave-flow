package io.github.nahawandmanai.leaveflow.notification;

import java.time.Instant;
import java.time.LocalDate;

/**
 * The leave event as this service reads it. It is deliberately its own class (not shared with leave-service),
 * so each service owns its model and only the JSON message format is the contract between them.
 */
public record LeaveEvent(
        Long leaveId,
        String employeeName,
        String type,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        Instant occurredAt) {
}
