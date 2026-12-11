import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApplicationsService, ClosingReason } from './applications.service';

@Component({
  selector: 'app-close-application-page',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <h2>Cerrar postulación</h2>
    <form [formGroup]="form" (ngSubmit)="save()">
      <label>
        Motivo de cierre
        <select formControlName="reason" aria-label="Motivo de cierre" required>
          <option value="" disabled>Elige…</option>
          <option value="NO_RESPONSE">Sin respuesta</option>
          <option value="NOT_INTERESTED">Ya no me interesa</option>
        </select>
      </label>
      <button type="submit" [disabled]="form.invalid">Cerrar postulación</button>
      <a routerLink="/">Cancelar</a>
    </form>
    @if (error(); as message) {
      <p role="alert">{{ message }}</p>
    }
  `,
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
    this.applications.closeApplication(this.applicationId, this.form.getRawValue().reason as ClosingReason).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (response: HttpErrorResponse) =>
        this.error.set(response.error?.detail ?? 'No se pudo cerrar la postulación. Intenta de nuevo.'),
    });
  }
}
