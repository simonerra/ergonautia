import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { FormActions } from '../../shared/form-actions/form-actions';
import { ApplicationsService } from '../applications.service';

/** Today in the person's time zone, as the API expects it: yyyy-MM-dd. */
function today(): string {
  const now = new Date();
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
}

@Component({
  selector: 'app-register-submission-page',
  imports: [ReactiveFormsModule, FormActions],
  templateUrl: './register-submission-page.html',
})
export class RegisterSubmissionPage {
  private readonly applications = inject(ApplicationsService);
  private readonly router = inject(Router);
  private readonly applicationId = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  protected readonly form = inject(NonNullableFormBuilder).group({
    submittedOn: [today(), Validators.required],
    channel: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  /** Why the API rejected the last attempt, if it did. */
  protected readonly error = signal<string | null>(null);

  protected save(): void {
    if (this.form.invalid) {
      return;
    }
    this.error.set(null);
    this.applications.registerSubmission(this.applicationId, this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl('/postulaciones'),
      error: (response: HttpErrorResponse) =>
        this.error.set(
          response.error?.detail ?? 'No se pudo registrar el envío. Intenta de nuevo.',
        ),
    });
  }
}
