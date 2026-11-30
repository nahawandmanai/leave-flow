export type LeaveType = 'ANNUAL' | 'SICK' | 'UNPAID';
export type LeaveStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface LeaveRequest {
  id: number;
  employeeName: string;
  type: LeaveType;
  startDate: string; // ISO date, e.g. 2026-12-01
  endDate: string;
  reason: string | null;
  status: LeaveStatus;
  createdAt: string;
}

export interface NewLeaveRequest {
  employeeName: string;
  type: LeaveType;
  startDate: string;
  endDate: string;
  reason?: string;
}

export interface Notification {
  id: string;
  message: string;
  receivedAt: string;
}
