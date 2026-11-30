package io.github.nahawandmanai.leaveflow.notification;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationMessagesTest {

    private static LeaveEvent event(String status) {
        return new LeaveEvent(7L, "Sara", "ANNUAL", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                status, Instant.now());
    }

    @Test
    void describesANewRequest() {
        assertThat(NotificationMessages.forEvent(event("PENDING")))
                .isEqualTo("New annual leave request from Sara (2026-12-01 → 2026-12-03)");
    }

    @Test
    void describesAnApproval() {
        assertThat(NotificationMessages.forEvent(event("APPROVED")))
                .isEqualTo("Sara's leave request #7 was approved");
    }

    @Test
    void describesARejection() {
        assertThat(NotificationMessages.forEvent(event("REJECTED")))
                .isEqualTo("Sara's leave request #7 was rejected");
    }

    @Test
    void handlesUnknownStatuses() {
        assertThat(NotificationMessages.forEvent(event("CANCELLED")))
                .isEqualTo("Leave request #7 was updated (CANCELLED)");
    }
}
