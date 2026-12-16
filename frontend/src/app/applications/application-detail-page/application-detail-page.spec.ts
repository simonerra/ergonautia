import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { ApplicationDetailPage } from './application-detail-page';
import { ApplicationDetail } from '../applications.service';

describe('ApplicationDetailPage', () => {
  const interested: ApplicationDetail = {
    id: '42',
    company: 'Acme',
    role: 'Backend Developer',
    status: 'INTERESTED',
    salaryExpectation: null,
    submission: null,
    closingReason: null,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ApplicationDetailPage],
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

  async function render(response: ApplicationDetail | { status: number }) {
    const fixture = TestBed.createComponent(ApplicationDetailPage);
    const request = TestBed.inject(HttpTestingController).expectOne('/api/applications/42');
    if ('status' in response && !('id' in response)) {
      request.flush(null, { status: response.status, statusText: 'Error' });
    } else {
      request.flush(response);
    }
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    return {
      text: page.textContent!.replace(/\s+/g, ' '),
      /** The value shown next to a label of the detail, or null when the label is not shown. */
      valueOf: (label: string) => {
        const term = Array.from(page.querySelectorAll('dt')).find(
          (dt) => dt.textContent?.trim() === label,
        );
        return term ? term.nextElementSibling!.textContent!.trim() : null;
      },
    };
  }

  it('shows the role, the company and the status in Spanish', async () => {
    const { text, valueOf } = await render({ ...interested, status: 'SUBMITTED' });

    expect(text).toContain('Backend Developer · Acme');
    expect(valueOf('Estado')).toBe('Enviada');
    expect(text).not.toContain('SUBMITTED');
  });

  it('shows the submission and the salary expectation, and no closing reason', async () => {
    const { valueOf } = await render({
      ...interested,
      status: 'SUBMITTED',
      submission: { submittedOn: '2026-12-09', channel: 'LinkedIn' },
      salaryExpectation: { amount: 2500000, currency: 'CLP', basis: 'NET' },
    });

    expect(valueOf('Envío')).toBe('2026-12-09 por LinkedIn');
    expect(valueOf('Expectativa de sueldo')).toBe('Pide $2.500.000 CLP líquido');
    expect(valueOf('Motivo de cierre')).toBeNull();
  });

  it('shows the closing reason of a closed application', async () => {
    const { valueOf } = await render({
      ...interested,
      status: 'CLOSED',
      closingReason: 'NOT_INTERESTED',
    });

    expect(valueOf('Motivo de cierre')).toBe('Ya no me interesa');
  });

  it('shows «Sin registrar» where the application has no submission or salary expectation', async () => {
    const { valueOf } = await render(interested);

    expect(valueOf('Envío')).toBe('Sin registrar');
    expect(valueOf('Expectativa de sueldo')).toBe('Sin registrar');
  });

  it('says the application does not exist when the API answers 404', async () => {
    const { text } = await render({ status: 404 });

    expect(text).toContain('No existe la postulación');
  });
});
