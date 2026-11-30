import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { LeaveForm } from './LeaveForm';

describe('LeaveForm', () => {
  it('submits a valid request', async () => {
    const onSubmit = vi.fn().mockResolvedValue(undefined);
    render(<LeaveForm onSubmit={onSubmit} />);

    await userEvent.type(screen.getByLabelText('Employee name'), 'Sara Ben Ali');
    await userEvent.selectOptions(screen.getByLabelText('Leave type'), 'SICK');
    await userEvent.type(screen.getByLabelText('Start date'), '2026-12-01');
    await userEvent.type(screen.getByLabelText('End date'), '2026-12-03');
    await userEvent.click(screen.getByRole('button', { name: 'Submit request' }));

    expect(onSubmit).toHaveBeenCalledWith({
      employeeName: 'Sara Ben Ali',
      type: 'SICK',
      startDate: '2026-12-01',
      endDate: '2026-12-03',
      reason: undefined,
    });
  });

  it('rejects an end date before the start date', async () => {
    const onSubmit = vi.fn();
    render(<LeaveForm onSubmit={onSubmit} />);

    await userEvent.type(screen.getByLabelText('Employee name'), 'Sara');
    await userEvent.type(screen.getByLabelText('Start date'), '2026-12-05');
    await userEvent.type(screen.getByLabelText('End date'), '2026-12-01');
    await userEvent.click(screen.getByRole('button', { name: 'Submit request' }));

    expect(screen.getByRole('alert')).toHaveTextContent('end date must be on or after');
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('shows the server error message when submission fails', async () => {
    const onSubmit = vi.fn().mockRejectedValue(new Error('Server unavailable'));
    render(<LeaveForm onSubmit={onSubmit} />);

    await userEvent.type(screen.getByLabelText('Employee name'), 'Sara');
    await userEvent.type(screen.getByLabelText('Start date'), '2026-12-01');
    await userEvent.type(screen.getByLabelText('End date'), '2026-12-02');
    await userEvent.click(screen.getByRole('button', { name: 'Submit request' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Server unavailable');
  });
});
