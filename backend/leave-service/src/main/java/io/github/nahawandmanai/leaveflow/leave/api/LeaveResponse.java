package io.github.nahawandmanai.leaveflow.leave.api;

import io.github.nahawandmanai.leaveflow.leave.domain.LeaveRequest;
import io.github.nahawandmanai.leaveflow.leave.domain.LeaveStatus;
import io.github.nahawandmanai.leaveflow.leave.domain.LeaveType;

import java.time.Instant;
import java.time.LocalDate;

public record LeaveResponse(
        Long id,
        String employeeName,
        LeaveType type,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        LeaveStatus status,
        Instant createdAt) {

    public static LeaveResponse from(LeaveRequest leave) {
        return new LeaveResponse(leave.getId(), leave.getEmployeeName(), leave.getType(), leave.getStartDate(),
                leave.getEndDate(), leave.getReason(), leave.getStatus(), leave.getCreatedAt());
    }
}
