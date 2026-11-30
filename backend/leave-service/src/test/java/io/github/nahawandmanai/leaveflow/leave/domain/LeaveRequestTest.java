package io.github.nahawandmanai.leaveflow.leave.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LeaveRequestTest {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_3 = LocalDate.of(2026, 12, 3);

    @Test
    void newRequestIsPending() {
        LeaveRequest leave = new LeaveRequest("Sara", LeaveType.ANNUAL, DEC_1, DEC_3, null);

        assertThat(leave.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(leave.getCreatedAt()).isNotNull();
    }

    @Test
    void rejectsEndDateBeforeStartDate() {
        assertThatThrownBy(() -> new LeaveRequest("Sara", LeaveType.ANNUAL, DEC_3, DEC_1, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void cannotDecideTwice() {
        LeaveRequest leave = new LeaveRequest("Sara", LeaveType.SICK, DEC_1, DEC_1, null);
        leave.approve();

        assertThatThrownBy(leave::reject)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already been approved");
    }
}
