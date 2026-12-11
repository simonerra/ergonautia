import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ApplicationsService } from './applications.service';

describe('ApplicationsService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
  });

  it('gets the detail of an application with GET /api/applications/{id}', () => {
    const service = TestBed.inject(ApplicationsService);
    const http = TestBed.inject(HttpTestingController);
    const detail = {
      id: '42',
      company: 'Acme',
      role: 'Backend Developer',
      status: 'INTERESTED',
      salaryExpectation: null,
      submission: null,
      closingReason: null,
    };
    let received: unknown;

    service.getDetail('42').subscribe((value) => (received = value));

    const request = http.expectOne('/api/applications/42');
    expect(request.request.method).toBe('GET');
    request.flush(detail);
    expect(received).toEqual(detail);
    http.verify();
  });

  it('sets the salary expectation with PUT /api/applications/{id}/salary-expectation', () => {
    const service = TestBed.inject(ApplicationsService);
    const http = TestBed.inject(HttpTestingController);
    const expectation = { amount: 2500000, currency: 'CLP', basis: 'NET' } as const;
    let done = false;

    service.setSalaryExpectation('42', expectation).subscribe(() => (done = true));

    const request = http.expectOne('/api/applications/42/salary-expectation');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(expectation);
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(done).toBe(true);
    http.verify();
  });

  it('registers the submission with POST /api/applications/{id}/submission', () => {
    const service = TestBed.inject(ApplicationsService);
    const http = TestBed.inject(HttpTestingController);
    const submission = { submittedOn: '2026-12-10', channel: 'LinkedIn' };
    let done = false;

    service.registerSubmission('42', submission).subscribe(() => (done = true));

    const request = http.expectOne('/api/applications/42/submission');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(submission);
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(done).toBe(true);
    http.verify();
  });

  it('closes the application with POST /api/applications/{id}/closure', () => {
    const service = TestBed.inject(ApplicationsService);
    const http = TestBed.inject(HttpTestingController);
    let done = false;

    service.closeApplication('42', 'NOT_INTERESTED').subscribe(() => (done = true));

    const request = http.expectOne('/api/applications/42/closure');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ reason: 'NOT_INTERESTED' });
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(done).toBe(true);
    http.verify();
  });
});
