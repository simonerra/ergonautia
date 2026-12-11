import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { applicationStatusLabel } from './application-status-labels';
import { ApplicationDetail, ApplicationsService, ClosingReason } from './applications.service';
import { describeSalaryExpectation } from './salary-expectation-format';

const closingReasonLabels: Record<ClosingReason, string> = {
  NO_RESPONSE: 'Sin respuesta',
  NOT_INTERESTED: 'Ya no me interesa',
};

@Component({
  selector: 'app-application-detail-page',
  imports: [RouterLink],
  template: `
    <a routerLink="/">Volver a las postulaciones</a>
    @if (detail(); as application) {
      <h2>{{ application.role }} · {{ application.company }}</h2>
      <dl>
        <dt>Estado</dt>
        <dd>{{ statusLabel(application.status) }}</dd>
        <dt>Envío</dt>
        <dd>
          @if (application.submission; as submission) {
            {{ submission.submittedOn }} por {{ submission.channel }}
          } @else {
            Sin registrar
          }
        </dd>
        <dt>Expectativa de sueldo</dt>
        <dd>
          @if (application.salaryExpectation; as expectation) {
            {{ describe(expectation) }}
          } @else {
            Sin registrar
          }
        </dd>
        @if (application.closingReason; as reason) {
          <dt>Motivo de cierre</dt>
          <dd>{{ closingReasonLabel(reason) }}</dd>
        }
      </dl>
    } @else if (error(); as message) {
      <p role="alert">{{ message }}</p>
    } @else {
      <p>Cargando…</p>
    }
  `,
})
export class ApplicationDetailPage {
  protected readonly detail = signal<ApplicationDetail | null>(null);

  /** Why the detail could not be loaded, if it could not. */
  protected readonly error = signal<string | null>(null);

  protected readonly statusLabel = applicationStatusLabel;
  protected readonly describe = describeSalaryExpectation;

  constructor() {
    const applicationId = inject(ActivatedRoute).snapshot.paramMap.get('id')!;
    inject(ApplicationsService)
      .getDetail(applicationId)
      .subscribe({
        next: (detail) => this.detail.set(detail),
        error: (response: HttpErrorResponse) =>
          this.error.set(
            response.status === 404
              ? 'No existe la postulación.'
              : 'No se pudo cargar la postulación. Intenta de nuevo.',
          ),
      });
  }

  protected closingReasonLabel(reason: ClosingReason): string {
    return closingReasonLabels[reason];
  }
}
