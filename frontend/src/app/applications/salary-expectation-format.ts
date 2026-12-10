import { SalaryExpectation } from './applications.service';

const basisLabels = { GROSS: 'bruto', NET: 'líquido' } as const;

const amountFormat = new Intl.NumberFormat('es-CL');

/** How a salary expectation is shown in the list, in Spanish: «Pide $2.500.000 CLP líquido». */
export function describeSalaryExpectation(expectation: SalaryExpectation): string {
  return `Pide $${amountFormat.format(expectation.amount)} ${expectation.currency} ${basisLabels[expectation.basis]}`;
}
