package io.github.nahawandmanai.leaveflow.leave.domain;

import io.github.nahawandmanai.leaveflow.leave.messaging.LeaveEvent;
import io.github.nahawandmanai.leaveflow.leave.messaging.LeaveEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 5);

    @Mock
    private LeaveRequestRepository repository;

    @Mock
    private LeaveEventPublisher publisher;

    @InjectMocks
    private LeaveService service;

    @Test
    void createSavesPendingRequestAndPublishesEvent() {
        when(repository.save(any(LeaveRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequest created = service.create("Sara", LeaveType.ANNUAL, START, END, "Family trip");

        assertThat(created.getStatus()).isEqualTo(LeaveStatus.PENDING);
        ArgumentCaptor<LeaveEvent> event = ArgumentCaptor.forClass(LeaveEvent.class);
        verify(publisher).publish(event.capture());
        assertThat(event.getValue().status()).isEqualTo(LeaveStatus.PENDING);
        assertThat(event.getValue().employeeName()).isEqualTo("Sara");
    }

    @Test
    void approveChangesStatusAndPublishesEvent() {
        LeaveRequest pending = new LeaveRequest("Sara", LeaveType.ANNUAL, START, END, null);
        when(repository.findById(1L)).thenReturn(Optional.of(pending));

        LeaveRequest approved = service.approve(1L);

        assertThat(approved.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        ArgumentCaptor<LeaveEvent> event = ArgumentCaptor.forClass(LeaveEvent.class);
        verify(publisher).publish(event.capture());
        assertThat(event.getValue().status()).isEqualTo(LeaveStatus.APPROVED);
    }

    @Test
    void rejectingAnAlreadyDecidedRequestFailsWithoutPublishing() {
        LeaveRequest approved = new LeaveRequest("Sara", LeaveType.ANNUAL, START, END, null);
        approved.approve();
        when(repository.findById(2L)).thenReturn(Optional.of(approved));

        assertThatThrownBy(() -> service.reject(2L)).isInstanceOf(IllegalStateException.class);
        verify(publisher, never()).publish(any());
    }

    @Test
    void approvingAnUnknownRequestThrowsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.approve(99L))
                .isInstanceOf(LeaveNotFoundException.class)
                .hasMessageContaining("99");
    }
}
