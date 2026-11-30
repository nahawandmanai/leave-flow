package io.github.nahawandmanai.leaveflow.notification;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** Keeps the most recent notifications in memory, newest first. */
@Component
public class NotificationStore {

    static final int CAPACITY = 50;

    private final Deque<Notification> notifications = new ArrayDeque<>();

    public synchronized void add(Notification notification) {
        notifications.addFirst(notification);
        while (notifications.size() > CAPACITY) {
            notifications.removeLast();
        }
    }

    public synchronized List<Notification> latest() {
        return List.copyOf(notifications);
    }
}
