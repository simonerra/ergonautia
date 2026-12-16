import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { StatusBadge } from '../../shared/status-badge/status-badge';
import { ApplicationDetail, ApplicationsService, ClosingReason } from '../applications.service';
import { describeSalaryExpectation } from '../salary-expectation-format';

const closingReasonLabels: Record<ClosingReason, string> = {
  NO_RESPONSE: 'Sin respuesta',
  NOT_INTERESTED: 'Ya no me interesa',
};

@Component({
  selector: 'app-application-detail-page',
  imports: [RouterLink, StatusBadge],
  templateUrl: './application-detail-page.html',
})
export class ApplicationDetailPage {
  protected readonly detail = signal<ApplicationDetail | null>(null);

  /** Why the detail could not be loaded, if it could not. */
  protected readonly error = signal<string | null>(null);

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
