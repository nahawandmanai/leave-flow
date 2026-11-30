import type { Notification } from '../types';

export function NotificationFeed({ notifications }: { notifications: Notification[] }) {
  return (
    <aside className="panel feed">
      <h2>Notifications</h2>
      <p className="hint">Delivered by the notification service through RabbitMQ</p>
      {notifications.length === 0 ? (
        <p className="empty">Nothing yet.</p>
      ) : (
        <ul>
          {notifications.map((n) => (
            <li key={n.id}>
              <span>{n.message}</span>
              <time dateTime={n.receivedAt}>{new Date(n.receivedAt).toLocaleTimeString()}</time>
            </li>
          ))}
        </ul>
      )}
    </aside>
  );
}
