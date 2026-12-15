import { Component, input } from '@angular/core';
import { ROTULO_STATUS, StatusChamado } from './chamado.model';

@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [class]="'badge-' + status().toLowerCase()">{{ rotulo[status()] }}</span>`,
})
export class StatusBadge {
  readonly status = input.required<StatusChamado>();
  protected readonly rotulo = ROTULO_STATUS;
}
