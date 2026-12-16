import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { FormActions } from '../../shared/form-actions/form-actions';
import { ApplicationsService, Currency, SalaryBasis } from '../applications.service';

@Component({
  selector: 'app-salary-expectation-page',
  imports: [ReactiveFormsModule, FormActions],
  templateUrl: './salary-expectation-page.html',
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
        next: () => this.router.navigateByUrl('/postulaciones'),
        error: (response: HttpErrorResponse) =>
          this.error.set(
            response.error?.detail ??
              'No se pudo guardar la expectativa de sueldo. Intenta de nuevo.',
          ),
      });
  }
}
