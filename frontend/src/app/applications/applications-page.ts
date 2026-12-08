import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ApplicationsService } from './applications.service';

@Component({
  selector: 'app-applications-page',
  template: `
    <h2>Postulaciones</h2>
    @if (applications(); as list) {
      @if (list.length === 0) {
        <p>Aún no hay postulaciones.</p>
      } @else {
        <ul>
          @for (application of list; track application.id) {
            <li>{{ application.role }} · {{ application.company }} ({{ application.status }})</li>
          }
        </ul>
      }
    } @else {
      <p>Cargando…</p>
    }
  `,
})
export class ApplicationsPage {
  protected readonly applications = toSignal(inject(ApplicationsService).list());
}
