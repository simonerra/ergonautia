import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { FormActions } from '../../shared/form-actions/form-actions';
import { ApplicationsService, ClosingReason } from '../applications.service';

@Component({
  selector: 'app-close-application-page',
  imports: [ReactiveFormsModule, FormActions],
  templateUrl: './close-application-page.html',
})
export class CloseApplicationPage {
  private readonly applications = inject(ApplicationsService);
  private readonly router = inject(Router);
  private readonly applicationId = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  protected readonly form = inject(NonNullableFormBuilder).group({
    reason: ['' as ClosingReason | '', Validators.required],
  });

  /** Why the API rejected the last attempt, if it did. */
  protected readonly error = signal<string | null>(null);

  protected save(): void {
    if (this.form.invalid) {
      return;
    }
    this.error.set(null);
    this.applications
      .closeApplication(this.applicationId, this.form.getRawValue().reason as ClosingReason)
      .subscribe({
        next: () => this.router.navigateByUrl('/postulaciones'),
        error: (response: HttpErrorResponse) =>
          this.error.set(
            response.error?.detail ?? 'No se pudo cerrar la postulación. Intenta de nuevo.',
          ),
      });
  }
}
