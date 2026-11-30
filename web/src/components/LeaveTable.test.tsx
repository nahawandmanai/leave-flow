import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { LeaveTable } from './LeaveTable';
import type { LeaveRequest } from '../types';

const leave = (id: number, status: LeaveRequest['status']): LeaveRequest => ({
  id,
  employeeName: `Employee ${id}`,
  type: 'ANNUAL',
  startDate: '2026-12-01',
  endDate: '2026-12-02',
  reason: null,
  status,
  createdAt: '2026-11-30T10:00:00Z',
});

describe('LeaveTable', () => {
  it('shows an empty state', () => {
    render(<LeaveTable leaves={[]} onApprove={vi.fn()} onReject={vi.fn()} />);
    expect(screen.getByText('No leave requests yet.')).toBeInTheDocument();
  });

  it('only offers actions for pending requests', async () => {
    const onApprove = vi.fn();
    render(<LeaveTable leaves={[leave(1, 'PENDING'), leave(2, 'APPROVED')]} onApprove={onApprove} onReject={vi.fn()} />);

    expect(screen.getAllByRole('button', { name: 'Approve' })).toHaveLength(1);
    await userEvent.click(screen.getByRole('button', { name: 'Approve' }));
    expect(onApprove).toHaveBeenCalledWith(1);
  });

  it('passes the status to the Stencil badge', () => {
    const { container } = render(<LeaveTable leaves={[leave(3, 'REJECTED')]} onApprove={vi.fn()} onReject={vi.fn()} />);
    expect(container.querySelector('lf-status-badge')).toHaveAttribute('status', 'REJECTED');
  });
});
