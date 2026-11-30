import { newSpecPage } from '@stencil/core/testing';
import { LfStatusBadge } from './lf-status-badge';

describe('lf-status-badge', () => {
  it('renders the approved label and style', async () => {
    const page = await newSpecPage({
      components: [LfStatusBadge],
      html: `<lf-status-badge status="APPROVED"></lf-status-badge>`,
    });
    const badge = page.root!.shadowRoot!.querySelector('.badge')!;
    expect(badge.textContent).toBe('Approved');
    expect(badge.classList.contains('badge--approved')).toBe(true);
  });

  it('accepts lowercase values', async () => {
    const page = await newSpecPage({
      components: [LfStatusBadge],
      html: `<lf-status-badge status="rejected"></lf-status-badge>`,
    });
    expect(page.root!.shadowRoot!.querySelector('.badge')!.textContent).toBe('Rejected');
  });

  it('falls back to pending for unknown values', async () => {
    const page = await newSpecPage({
      components: [LfStatusBadge],
      html: `<lf-status-badge status="SOMETHING"></lf-status-badge>`,
    });
    expect(page.root!.shadowRoot!.querySelector('.badge')!.textContent).toBe('Pending');
    expect(page.root!.getAttribute('aria-label')).toBe('Status: Pending');
  });
});
