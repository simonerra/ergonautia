import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApplicationsService, Currency, SalaryBasis } from './applications.service';

@Component({
  selector: 'app-salary-expectation-page',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <h2>Expectativa de sueldo</h2>
    <form [formGroup]="form" (ngSubmit)="save()">
      <label>
        Monto mensual
        <input formControlName="amount" aria-label="Monto mensual" type="number" min="1" step="1" required />
      </label>
      <label>
        Moneda
        <select formControlName="currency" aria-label="Moneda" required>
          <option value="" disabled>Elige…</option>
          <option value="CLP">CLP</option>
          <option value="USD">USD</option>
        </select>
      </label>
      <label>
        Bruto o líquido
        <select formControlName="basis" aria-label="Bruto o líquido" required>
          <option value="" disabled>Elige…</option>
          <option value="GROSS">Bruto</option>
          <option value="NET">Líquido</option>
        </select>
      </label>
      <button type="submit" [disabled]="form.invalid">Guardar</button>
      <a routerLink="/">Cancelar</a>
    </form>
    @if (error(); as message) {
      <p role="alert">{{ message }}</p>
    }
  `,
})
export class SalaryExpectationPage {
  private readonly applications = inject(ApplicationsService);
  private readonly router = inject(Router);
  private readonly applicationId = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  protected readonly form = inject(NonNullableFormBuilder).group({
    amount: [null as number | null, [Validators.required, Validators.min(1)]],
    currency: ['' as Currency | '', Validators.required],
    basis: ['' as SalaryBasis | '', Validators.required],
  });

  /** Why the API rejected the last attempt, if it did. */
  protected readonly error = signal<string | null>(null);

  protected save(): void {
    if (this.form.invalid) {
      return;
    }
    const { amount, currency, basis } = this.form.getRawValue();
    this.error.set(null);
    this.applications
      .setSalaryExpectation(this.applicationId, {
        amount: amount!,
        currency: currency as Currency,
        basis: basis as SalaryBasis,
      })
      .subscribe({
        next: () => this.router.navigateByUrl('/'),
        error: (response: HttpErrorResponse) =>
          this.error.set(response.error?.detail ?? 'No se pudo guardar la expectativa de sueldo. Intenta de nuevo.'),
      });
  }
}
