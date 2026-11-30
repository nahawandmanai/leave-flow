package io.github.nahawandmanai.leaveflow.notification;

import java.util.Locale;

/** Turns a leave event into a human-readable notification. */
public final class NotificationMessages {

    private NotificationMessages() {
    }

    public static String forEvent(LeaveEvent event) {
        String status = event.status() == null ? "" : event.status().toUpperCase(Locale.ROOT);
        return switch (status) {
            case "PENDING" -> "New %s leave request from %s (%s → %s)".formatted(
                    typeLabel(event.type()), event.employeeName(), event.startDate(), event.endDate());
            case "APPROVED" -> "%s's leave request #%d was approved".formatted(event.employeeName(), event.leaveId());
            case "REJECTED" -> "%s's leave request #%d was rejected".formatted(event.employeeName(), event.leaveId());
            default -> "Leave request #%d was updated (%s)".formatted(event.leaveId(), event.status());
        };
    }

    private static String typeLabel(String type) {
        return type == null ? "" : type.toLowerCase(Locale.ROOT);
    }
}
