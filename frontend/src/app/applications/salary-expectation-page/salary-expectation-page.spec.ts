import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { SalaryExpectationPage } from './salary-expectation-page';

describe('SalaryExpectationPage', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [SalaryExpectationPage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '42' }) } },
        },
      ],
    });
  });

  async function render() {
    const fixture = TestBed.createComponent(SalaryExpectationPage);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const fill = async (label: string, value: string, event: 'input' | 'change') => {
      const field = page.querySelector<HTMLInputElement | HTMLSelectElement>(
        `[aria-label="${label}"]`,
      )!;
      field.value = value;
      field.dispatchEvent(new Event(event));
      await fixture.whenStable();
    };
    const type = (label: string, value: string) => fill(label, value, 'input');
    const choose = (label: string, value: string) => fill(label, value, 'change');
    const submit = async () => {
      page.querySelector('form')!.dispatchEvent(new Event('submit'));
      await fixture.whenStable();
    };
    return { fixture, page, type, choose, submit };
  }

  it('does not send the salary expectation without amount, currency or basis', async () => {
    const { page, type, choose, submit } = await render();

    await type('Monto mensual', '2500000');
    await choose('Moneda', 'CLP');
    await submit();

    expect(page.querySelector<HTMLButtonElement>('button[type="submit"]')!.disabled).toBe(true);
    TestBed.inject(HttpTestingController).expectNone('/api/applications/42/salary-expectation');
  });

  it('does not send an amount of zero', async () => {
    const { page, type, choose, submit } = await render();

    await type('Monto mensual', '0');
    await choose('Moneda', 'CLP');
    await choose('Bruto o líquido', 'NET');
    await submit();

    expect(page.querySelector<HTMLButtonElement>('button[type="submit"]')!.disabled).toBe(true);
    TestBed.inject(HttpTestingController).expectNone('/api/applications/42/salary-expectation');
  });

  it('sends the salary expectation and goes back to the list', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { type, choose, submit } = await render();

    await type('Monto mensual', '2500000');
    await choose('Moneda', 'CLP');
    await choose('Bruto o líquido', 'NET');
    await submit();

    const request = TestBed.inject(HttpTestingController).expectOne(
      '/api/applications/42/salary-expectation',
    );
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ amount: 2500000, currency: 'CLP', basis: 'NET' });
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(navigate).toHaveBeenCalledWith('/postulaciones');
  });

  it('shows why the API rejected the salary expectation and stays on the form', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { fixture, page, type, choose, submit } = await render();

    await type('Monto mensual', '2500000');
    await choose('Moneda', 'USD');
    await choose('Bruto o líquido', 'GROSS');
    await submit();
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications/42/salary-expectation')
      .flush(
        { status: 409, title: 'Conflicto', detail: 'La postulación está terminada' },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();

    expect(page.querySelector('[role="alert"]')?.textContent).toContain(
      'La postulación está terminada',
    );
    expect(navigate).not.toHaveBeenCalled();
  });
});
