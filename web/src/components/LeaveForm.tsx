import { useState, type FormEvent } from 'react';
import type { LeaveType, NewLeaveRequest } from '../types';

interface Props {
  onSubmit: (request: NewLeaveRequest) => Promise<void> | void;
}

const EMPTY = { employeeName: '', type: 'ANNUAL' as LeaveType, startDate: '', endDate: '', reason: '' };

export function LeaveForm({ onSubmit }: Props) {
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const update = (field: keyof typeof EMPTY, value: string) => setForm((f) => ({ ...f, [field]: value }));

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (!form.employeeName.trim() || !form.startDate || !form.endDate) {
      setError('Please fill in the employee name and both dates.');
      return;
    }
    if (form.endDate < form.startDate) {
      setError('The end date must be on or after the start date.');
      return;
    }
    setError(null);
    setSubmitting(true);
    try {
      await onSubmit({ ...form, employeeName: form.employeeName.trim(), reason: form.reason.trim() || undefined });
      setForm(EMPTY);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Something went wrong.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form className="panel form" onSubmit={handleSubmit} noValidate>
      <h2>New leave request</h2>
      <label>
        Employee name
        <input value={form.employeeName} onChange={(e) => update('employeeName', e.target.value)} />
      </label>
      <label>
        Leave type
        <select value={form.type} onChange={(e) => update('type', e.target.value)}>
          <option value="ANNUAL">Annual leave</option>
          <option value="SICK">Sick leave</option>
          <option value="UNPAID">Unpaid leave</option>
        </select>
      </label>
      <div className="row">
        <label>
          Start date
          <input type="date" value={form.startDate} onChange={(e) => update('startDate', e.target.value)} />
        </label>
        <label>
          End date
          <input type="date" value={form.endDate} onChange={(e) => update('endDate', e.target.value)} />
        </label>
      </div>
      <label>
        Reason (optional)
        <textarea rows={2} value={form.reason} onChange={(e) => update('reason', e.target.value)} />
      </label>
      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}
      <button type="submit" disabled={submitting}>
        {submitting ? 'Submitting…' : 'Submit request'}
      </button>
    </form>
  );
}
