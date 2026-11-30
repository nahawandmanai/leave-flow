// Lets TypeScript/JSX know about the StencilJS web components from leave-flow-ui.
import type { DetailedHTMLProps, HTMLAttributes } from 'react';

type WebComponentProps<T> = DetailedHTMLProps<HTMLAttributes<HTMLElement>, HTMLElement> & T;

declare module 'react' {
  // eslint-disable-next-line @typescript-eslint/no-namespace
  namespace JSX {
    interface IntrinsicElements {
      'lf-status-badge': WebComponentProps<{ status?: string }>;
      'lf-stat-card': WebComponentProps<{
        label?: string;
        value?: number;
        tone?: 'neutral' | 'warning' | 'success' | 'danger';
      }>;
    }
  }
}
