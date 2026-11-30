import type { LeaveRequest } from '../types';

interface Props {
  leaves: LeaveRequest[];
  onApprove: (id: number) => void;
  onReject: (id: number) => void;
}

const TYPE_LABELS = { ANNUAL: 'Annual', SICK: 'Sick', UNPAID: 'Unpaid' } as const;

export function LeaveTable({ leaves, onApprove, onReject }: Props) {
  if (leaves.length === 0) {
    return <p className="panel empty">No leave requests yet.</p>;
  }
  return (
    <table className="panel table">
      <thead>
        <tr>
          <th>Employee</th>
          <th>Type</th>
          <th>Dates</th>
          <th>Status</th>
          <th aria-label="Actions" />
        </tr>
      </thead>
      <tbody>
        {leaves.map((leave) => (
          <tr key={leave.id}>
            <td>{leave.employeeName}</td>
            <td>{TYPE_LABELS[leave.type]}</td>
            <td>
              {leave.startDate} → {leave.endDate}
            </td>
            <td>
              <lf-status-badge status={leave.status} />
            </td>
            <td>
              {leave.status === 'PENDING' && (
                <div className="actions">
                  <button onClick={() => onApprove(leave.id)}>Approve</button>
                  <button className="secondary" onClick={() => onReject(leave.id)}>
                    Reject
                  </button>
                </div>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
