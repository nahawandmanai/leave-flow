package io.github.nahawandmanai.leaveflow.notification;

import java.time.Instant;

public record Notification(String id, String message, Instant receivedAt) {
}
