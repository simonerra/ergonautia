import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { apiUrl } from '../shared/api';

/** What the form sends: company and role are required; url and description are optional. */
export interface NewJobPosting {
  company: string;
  role: string;
  url?: string;
  description?: string;
}

export interface CreatedJobPosting {
  id: string;
}

@Injectable({ providedIn: 'root' })
export class JobPostingsService {
  private readonly http = inject(HttpClient);

  /** Marks a job posting of interest: the API saves it and creates its application. */
  register(posting: NewJobPosting): Observable<CreatedJobPosting> {
    return this.http.post<CreatedJobPosting>(apiUrl('job-postings'), posting);
  }
}
