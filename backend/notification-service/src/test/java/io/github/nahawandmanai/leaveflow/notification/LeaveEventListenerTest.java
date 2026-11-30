package io.github.nahawandmanai.leaveflow.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LeaveEventListenerTest {

    @Mock
    private NotificationStore store;

    @InjectMocks
    private LeaveEventListener listener;

    @Test
    void storesANotificationForEachEvent() {
        LeaveEvent event = new LeaveEvent(3L, "Amine", "SICK", LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 2), "APPROVED", Instant.now());

        listener.onLeaveEvent(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(store).add(captor.capture());
        assertThat(captor.getValue().message()).isEqualTo("Amine's leave request #3 was approved");
        assertThat(captor.getValue().id()).isNotBlank();
    }
}
