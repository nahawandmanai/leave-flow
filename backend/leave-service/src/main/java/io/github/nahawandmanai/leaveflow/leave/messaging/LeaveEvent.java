package io.github.nahawandmanai.leaveflow.leave.messaging;

import io.github.nahawandmanai.leaveflow.leave.domain.LeaveRequest;
import io.github.nahawandmanai.leaveflow.leave.domain.LeaveStatus;
import io.github.nahawandmanai.leaveflow.leave.domain.LeaveType;

import java.time.Instant;
import java.time.LocalDate;

/** Message published to RabbitMQ every time a leave request is created or decided. */
public record LeaveEvent(
        Long leaveId,
        String employeeName,
        LeaveType type,
        LocalDate startDate,
        LocalDate endDate,
        LeaveStatus status,
        Instant occurredAt) {

    public static LeaveEvent from(LeaveRequest leave) {
        return new LeaveEvent(leave.getId(), leave.getEmployeeName(), leave.getType(), leave.getStartDate(),
                leave.getEndDate(), leave.getStatus(), Instant.now());
    }
}
