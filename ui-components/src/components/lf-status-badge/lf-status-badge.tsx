import { Component, Host, Prop, h } from '@stencil/core';

export type LeaveStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

const LABELS: Record<LeaveStatus, string> = {
  PENDING: 'Pending',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
};

/**
 * Coloured pill that shows the status of a leave request.
 */
@Component({
  tag: 'lf-status-badge',
  styleUrl: 'lf-status-badge.css',
  shadow: true,
})
export class LfStatusBadge {
  /** Status of the leave request. Unknown values fall back to PENDING. */
  @Prop({ reflect: true }) status: LeaveStatus = 'PENDING';

  private get normalizedStatus(): LeaveStatus {
    const value = (this.status || '').toUpperCase() as LeaveStatus;
    return value in LABELS ? value : 'PENDING';
  }

  render() {
    const status = this.normalizedStatus;
    return (
      <Host role="status" aria-label={`Status: ${LABELS[status]}`}>
        <span class={`badge badge--${status.toLowerCase()}`} part="badge">
          {LABELS[status]}
        </span>
      </Host>
    );
  }
}
