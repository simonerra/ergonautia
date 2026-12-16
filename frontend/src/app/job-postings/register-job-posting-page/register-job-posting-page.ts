import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { FormActions } from '../../shared/form-actions/form-actions';
import { JobPostingsService } from '../job-postings.service';

/** A field with something more than spaces. */
const notBlank = Validators.pattern(/\S/);

@Component({
  selector: 'app-register-job-posting-page',
  imports: [ReactiveFormsModule, FormActions],
  templateUrl: './register-job-posting-page.html',
})
export class RegisterJobPostingPage {
  private readonly jobPostings = inject(JobPostingsService);
  private readonly router = inject(Router);

  protected readonly form = inject(NonNullableFormBuilder).group({
    company: ['', [Validators.required, notBlank]],
    role: ['', [Validators.required, notBlank]],
    url: [''],
    description: [''],
  });

  /** Why the API rejected the last attempt, if it did. */
  protected readonly error = signal<string | null>(null);

  protected save(): void {
    if (this.form.invalid) {
      return;
    }
    this.error.set(null);
    this.jobPostings.register(this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl('/postulaciones'),
      error: (response: HttpErrorResponse) =>
        this.error.set(response.error?.detail ?? 'No se pudo guardar el aviso. Intenta de nuevo.'),
    });
  }
}
