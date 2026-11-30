package io.github.nahawandmanai.leaveflow.leave.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A leave request. Status changes go through {@link #approve()} and {@link #reject()},
 * so the "only pending requests can be decided" rule lives in one place.
 */
@Entity
@Table(name = "leave_requests")
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String employeeName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveType type;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    protected LeaveRequest() {
        // required by JPA
    }

    public LeaveRequest(String employeeName, LeaveType type, LocalDate startDate, LocalDate endDate, String reason) {
        this.employeeName = Objects.requireNonNull(employeeName);
        this.type = Objects.requireNonNull(type);
        this.startDate = Objects.requireNonNull(startDate);
        this.endDate = Objects.requireNonNull(endDate);
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must be on or after startDate");
        }
        this.reason = reason;
        this.status = LeaveStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public void approve() {
        ensurePending();
        this.status = LeaveStatus.APPROVED;
    }

    public void reject() {
        ensurePending();
        this.status = LeaveStatus.REJECTED;
    }

    private void ensurePending() {
        if (status != LeaveStatus.PENDING) {
            throw new IllegalStateException(
                    "Leave request " + id + " has already been " + status.name().toLowerCase());
        }
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public LeaveType getType() {
        return type;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
