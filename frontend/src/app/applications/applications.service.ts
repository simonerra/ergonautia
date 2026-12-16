import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { apiUrl } from '../shared/api';

export type Currency = 'CLP' | 'USD';

/** Whether the amount is before (gross) or after (net) legal deductions. */
export type SalaryBasis = 'GROSS' | 'NET';

/** What the person asks for in an application: a monthly amount, its currency and basis. */
export interface SalaryExpectation {
  amount: number;
  currency: Currency;
  basis: SalaryBasis;
}

/** That the person sent the application: the date (yyyy-MM-dd) and the channel. */
export interface Submission {
  submittedOn: string;
  channel: string;
}

/** Why the person closes an application: no answer, or it no longer interests them. */
export type ClosingReason = 'NO_RESPONSE' | 'NOT_INTERESTED';

export interface ApplicationSummary {
  id: string;
  company: string;
  role: string;
  status: string;
  salaryExpectation: SalaryExpectation | null;
  submission: Submission | null;
}

/** The current data of one application, as the detail page shows it; what it does not have comes as null. */
export interface ApplicationDetail {
  id: string;
  company: string;
  role: string;
  status: string;
  salaryExpectation: SalaryExpectation | null;
  submission: Submission | null;
  closingReason: ClosingReason | null;
}

@Injectable({ providedIn: 'root' })
export class ApplicationsService {
  private readonly http = inject(HttpClient);

  list(): Observable<ApplicationSummary[]> {
    return this.http.get<ApplicationSummary[]>(apiUrl('applications'));
  }

  /** The current data of one application; an unknown id answers 404. */
  getDetail(applicationId: string): Observable<ApplicationDetail> {
    return this.http.get<ApplicationDetail>(apiUrl(`applications/${applicationId}`));
  }

  /** Defines the salary expectation of an application; a new one replaces the previous one. */
  setSalaryExpectation(applicationId: string, expectation: SalaryExpectation): Observable<void> {
    return this.http.put<void>(
      apiUrl(`applications/${applicationId}/salary-expectation`),
      expectation,
    );
  }

  /** Registers that the application was sent: it goes from interested to submitted, only once. */
  registerSubmission(applicationId: string, submission: Submission): Observable<void> {
    return this.http.post<void>(apiUrl(`applications/${applicationId}/submission`), submission);
  }

  /** Closes an interested or submitted application with its reason; it becomes closed, a final status. */
  closeApplication(applicationId: string, reason: ClosingReason): Observable<void> {
    return this.http.post<void>(apiUrl(`applications/${applicationId}/closure`), { reason });
  }
}
