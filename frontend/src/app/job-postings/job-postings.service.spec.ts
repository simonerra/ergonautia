import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { JobPostingsService } from './job-postings.service';

describe('JobPostingsService', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
  });

  it('registers a job posting with POST /api/job-postings and returns its id', () => {
    const service = TestBed.inject(JobPostingsService);
    const http = TestBed.inject(HttpTestingController);
    const posting = {
      company: 'Acme',
      role: 'Backend Developer',
      url: 'https://acme.com/empleos/42',
      description: 'Buscamos backend con Java',
    };
    let id: string | undefined;

    service.register(posting).subscribe((created) => (id = created.id));

    const request = http.expectOne('/api/job-postings');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(posting);
    request.flush({ id: '42' }, { status: 201, statusText: 'Created' });
    expect(id).toBe('42');
    http.verify();
  });
});
