import type { LeaveRequest, NewLeaveRequest, Notification } from './types';

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  });
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new Error(body?.message ?? `Request failed with status ${response.status}`);
  }
  return response.json() as Promise<T>;
}

export const api = {
  listLeaves: () => request<LeaveRequest[]>('/api/leaves'),
  createLeave: (payload: NewLeaveRequest) =>
    request<LeaveRequest>('/api/leaves', { method: 'POST', body: JSON.stringify(payload) }),
  approve: (id: number) => request<LeaveRequest>(`/api/leaves/${id}/approve`, { method: 'POST' }),
  reject: (id: number) => request<LeaveRequest>(`/api/leaves/${id}/reject`, { method: 'POST' }),
  listNotifications: () => request<Notification[]>('/api/notifications'),
};
