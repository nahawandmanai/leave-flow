package io.github.nahawandmanai.leaveflow.notification;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationStoreTest {

    @Test
    void returnsNewestFirst() {
        NotificationStore store = new NotificationStore();
        store.add(new Notification("1", "first", Instant.now()));
        store.add(new Notification("2", "second", Instant.now()));

        assertThat(store.latest()).extracting(Notification::message).containsExactly("second", "first");
    }

    @Test
    void keepsOnlyTheMostRecentNotifications() {
        NotificationStore store = new NotificationStore();
        for (int i = 1; i <= NotificationStore.CAPACITY + 5; i++) {
            store.add(new Notification(String.valueOf(i), "message " + i, Instant.now()));
        }

        assertThat(store.latest()).hasSize(NotificationStore.CAPACITY);
        assertThat(store.latest().get(0).message()).isEqualTo("message " + (NotificationStore.CAPACITY + 5));
    }
}
