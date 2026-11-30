import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import {
  defineCustomElementLfStatCard,
  defineCustomElementLfStatusBadge,
} from 'leave-flow-ui/components';
import App from './App';
import './index.css';

// Register the StencilJS web components once, before React renders them
defineCustomElementLfStatusBadge();
defineCustomElementLfStatCard();

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
