import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { applicationStatusLabel, isFinalStatus } from './application-status-labels';
import { ApplicationsService } from './applications.service';
import { describeSalaryExpectation } from './salary-expectation-format';

@Component({
  selector: 'app-applications-page',
  imports: [RouterLink],
  template: `
    <h2>Postulaciones</h2>
    <a routerLink="/avisos/nuevo">Registrar aviso</a>
    @if (applications(); as list) {
      @if (list.length === 0) {
        <p>Aún no hay postulaciones.</p>
      } @else {
        <ul>
          @for (application of list; track application.id) {
            <li>
              {{ application.role }} · {{ application.company }} ({{ statusLabel(application.status) }})
              @if (application.salaryExpectation; as expectation) {
                · {{ describe(expectation) }}
              }
              @if (!isFinal(application.status)) {
                ·
                <a [routerLink]="['/postulaciones', application.id, 'expectativa-sueldo']">Expectativa de sueldo</a>
              }
              @if (application.status === 'INTERESTED') {
                ·
                <a [routerLink]="['/postulaciones', application.id, 'envio']">Registrar envío</a>
              }
              @if (canClose(application.status)) {
                ·
                <a [routerLink]="['/postulaciones', application.id, 'cierre']">Cerrar</a>
              }
            </li>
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
  protected readonly statusLabel = applicationStatusLabel;
  protected readonly isFinal = isFinalStatus;
  protected readonly describe = describeSalaryExpectation;

  /** Closing is only for interested or submitted applications (R11); later on, the person withdraws. */
  protected canClose(status: string): boolean {
    return status === 'INTERESTED' || status === 'SUBMITTED';
  }
}
