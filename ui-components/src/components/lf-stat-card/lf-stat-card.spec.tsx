import { newSpecPage } from '@stencil/core/testing';
import { LfStatCard } from './lf-stat-card';

describe('lf-stat-card', () => {
  it('renders value, label and tone', async () => {
    const page = await newSpecPage({
      components: [LfStatCard],
      html: `<lf-stat-card label="Pending" value="3" tone="warning"></lf-stat-card>`,
    });
    const root = page.root!.shadowRoot!;
    expect(root.querySelector('.value')!.textContent).toBe('3');
    expect(root.querySelector('.label')!.textContent).toBe('Pending');
    expect(root.querySelector('.card')!.classList.contains('card--warning')).toBe(true);
  });

  it('updates when the value property changes', async () => {
    const page = await newSpecPage({
      components: [LfStatCard],
      html: `<lf-stat-card label="Approved"></lf-stat-card>`,
    });
    page.root!.value = 7;
    await page.waitForChanges();
    expect(page.root!.shadowRoot!.querySelector('.value')!.textContent).toBe('7');
  });
});
