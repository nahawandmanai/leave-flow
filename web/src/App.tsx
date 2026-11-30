import { useCallback, useEffect, useState } from 'react';
import { api } from './api';
import { LeaveForm } from './components/LeaveForm';
import { LeaveTable } from './components/LeaveTable';
import { NotificationFeed } from './components/NotificationFeed';
import type { LeaveRequest, NewLeaveRequest, Notification } from './types';

const POLL_INTERVAL_MS = 3000;

export default function App() {
  const [leaves, setLeaves] = useState<LeaveRequest[]>([]);
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    try {
      const [leaveList, notificationList] = await Promise.all([api.listLeaves(), api.listNotifications()]);
      setLeaves(leaveList);
      setNotifications(notificationList);
      setError(null);
    } catch {
      setError('Cannot reach the backend services. Are they running?');
    }
  }, []);

  useEffect(() => {
    refresh();
    const timer = setInterval(refresh, POLL_INTERVAL_MS);
    return () => clearInterval(timer);
  }, [refresh]);

  async function handleCreate(request: NewLeaveRequest) {
    await api.createLeave(request);
    await refresh();
  }

  async function handleDecision(action: (id: number) => Promise<LeaveRequest>, id: number) {
    try {
      await action(id);
      await refresh();
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Action failed.');
    }
  }

  const count = (status: LeaveRequest['status']) => leaves.filter((l) => l.status === status).length;

  return (
    <div className="app">
      <header>
        <h1>LeaveFlow</h1>
        <p>Submit, approve and track employee leave requests.</p>
      </header>

      <section className="stats" aria-label="Summary">
        <lf-stat-card label="Pending" value={count('PENDING')} tone="warning" />
        <lf-stat-card label="Approved" value={count('APPROVED')} tone="success" />
        <lf-stat-card label="Rejected" value={count('REJECTED')} tone="danger" />
      </section>

      {error && (
        <p role="alert" className="error banner">
          {error}
        </p>
      )}

      <main className="layout">
        <div className="main-column">
          <LeaveForm onSubmit={handleCreate} />
          <LeaveTable
            leaves={leaves}
            onApprove={(id) => handleDecision(api.approve, id)}
            onReject={(id) => handleDecision(api.reject, id)}
          />
        </div>
        <NotificationFeed notifications={notifications} />
      </main>
    </div>
  );
}
