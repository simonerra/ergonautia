import { Component, computed, input } from '@angular/core';
import { applicationStatusLabel } from '../../applications/application-status-labels';

/** The status of an application as a pill, with its Spanish name. */
@Component({
  selector: 'app-status-badge',
  template: `<span class="badge rounded-pill text-bg-light border">{{ label() }}</span>`,
})
export class StatusBadge {
  readonly status = input.required<string>();
  protected readonly label = computed(() => applicationStatusLabel(this.status()));
}
