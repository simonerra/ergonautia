import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { RegisterSubmissionPage } from './register-submission-page';

describe('RegisterSubmissionPage', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RegisterSubmissionPage],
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
    const fixture = TestBed.createComponent(RegisterSubmissionPage);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const field = (label: string) =>
      page.querySelector<HTMLInputElement>(`[aria-label="${label}"]`)!;
    const type = async (label: string, value: string) => {
      field(label).value = value;
      field(label).dispatchEvent(new Event('input'));
      await fixture.whenStable();
    };
    const submit = async () => {
      page.querySelector('form')!.dispatchEvent(new Event('submit'));
      await fixture.whenStable();
    };
    return { fixture, page, field, type, submit };
  }

  function localToday(): string {
    const now = new Date();
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
  }

  it('suggests today as the submission date', async () => {
    const { field } = await render();

    expect(field('Fecha de envío').value).toBe(localToday());
  });

  it('does not send the submission without a channel', async () => {
    const { page, type, submit } = await render();

    await type('Canal', '   ');
    await submit();

    expect(page.querySelector<HTMLButtonElement>('button[type="submit"]')!.disabled).toBe(true);
    TestBed.inject(HttpTestingController).expectNone('/api/applications/42/submission');
  });

  it('sends the submission and goes back to the list', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { type, submit } = await render();

    await type('Fecha de envío', '2026-12-01');
    await type('Canal', 'LinkedIn');
    await submit();

    const request = TestBed.inject(HttpTestingController).expectOne(
      '/api/applications/42/submission',
    );
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ submittedOn: '2026-12-01', channel: 'LinkedIn' });
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(navigate).toHaveBeenCalledWith('/postulaciones');
  });

  it('shows why the API rejected the submission and stays on the form', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { fixture, page, type, submit } = await render();

    await type('Canal', 'LinkedIn');
    await submit();
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications/42/submission')
      .flush(
        { status: 409, title: 'Conflicto', detail: 'La postulación ya fue enviada' },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();

    expect(page.querySelector('[role="alert"]')?.textContent).toContain(
      'La postulación ya fue enviada',
    );
    expect(navigate).not.toHaveBeenCalled();
  });
});
