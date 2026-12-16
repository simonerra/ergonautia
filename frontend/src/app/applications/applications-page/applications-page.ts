import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { StatusBadge } from '../../shared/status-badge/status-badge';
import { isFinalStatus } from '../application-status-labels';
import { groupByStatus } from '../applications-by-status';
import { ApplicationsService } from '../applications.service';
import { describeSalaryExpectation } from '../salary-expectation-format';

@Component({
  selector: 'app-applications-page',
  imports: [RouterLink, StatusBadge],
  templateUrl: './applications-page.html',
})
export class ApplicationsPage {
  protected readonly applications = toSignal(inject(ApplicationsService).list());
  protected readonly isFinal = isFinalStatus;
  protected readonly describe = describeSalaryExpectation;
  protected readonly groups = groupByStatus;

  /** Closing is only for interested or submitted applications (R11); later on, the person withdraws. */
  protected canClose(status: string): boolean {
    return status === 'INTERESTED' || status === 'SUBMITTED';
  }
}
