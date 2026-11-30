import { Component, Prop, h } from '@stencil/core';

/**
 * Small dashboard card showing one number with a label.
 */
@Component({
  tag: 'lf-stat-card',
  styleUrl: 'lf-stat-card.css',
  shadow: true,
})
export class LfStatCard {
  /** Text shown under the number. */
  @Prop() label = '';

  /** The number to display. */
  @Prop() value = 0;

  /** Visual accent: neutral, warning, success or danger. */
  @Prop() tone: 'neutral' | 'warning' | 'success' | 'danger' = 'neutral';

  render() {
    return (
      <div class={`card card--${this.tone}`} part="card">
        <span class="value">{this.value}</span>
        <span class="label">{this.label}</span>
      </div>
    );
  }
}
