import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { JobPostingsService } from './job-postings.service';

/** A field with something more than spaces. */
const notBlank = Validators.pattern(/\S/);

@Component({
  selector: 'app-register-job-posting-page',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <h2>Registrar aviso de interés</h2>
    <form [formGroup]="form" (ngSubmit)="save()">
      <label>
        Empresa
        <input formControlName="company" aria-label="Empresa" required />
      </label>
      <label>
        Cargo
        <input formControlName="role" aria-label="Cargo" required />
      </label>
      <label>
        Enlace
        <input formControlName="url" aria-label="Enlace" type="url" placeholder="https://" />
      </label>
      <label>
        Texto del aviso
        <textarea formControlName="description" aria-label="Texto del aviso" rows="6"></textarea>
      </label>
      <button type="submit" [disabled]="form.invalid">Guardar</button>
      <a routerLink="/">Cancelar</a>
    </form>
    @if (error(); as message) {
      <p role="alert">{{ message }}</p>
    }
  `,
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
      next: () => this.router.navigateByUrl('/'),
      error: (response: HttpErrorResponse) =>
        this.error.set(response.error?.detail ?? 'No se pudo guardar el aviso. Intenta de nuevo.'),
    });
  }
}
