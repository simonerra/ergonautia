import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ApplicationsPage } from './applications-page';

describe('ApplicationsPage', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ApplicationsPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
  });

  it('shows an empty state when there are no applications', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController).expectOne('/api/applications').flush([]);
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Aún no hay postulaciones',
    );
  });

  it('shows each application with its status in Spanish', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([{ id: '1', company: 'Acme', role: 'Backend Developer', status: 'INTERESTED' }]);
    await fixture.whenStable();

    const item = (fixture.nativeElement as HTMLElement).querySelector('tbody tr')!;
    expect(item.textContent).toContain('Backend Developer · Acme');
    expect(item.textContent).toContain('Interesado');
    expect(item.textContent).not.toContain('INTERESTED');
  });

  it('links every application to its detail, whatever its status', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: null,
        },
        {
          id: '2',
          company: 'Globex',
          role: 'Frontend Developer',
          status: 'CLOSED',
          salaryExpectation: null,
        },
      ]);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('a[href="/postulaciones/1"]')?.textContent).toContain('Detalle');
    expect(page.querySelector('a[href="/postulaciones/2"]')?.textContent).toContain('Detalle');
  });

  it('offers to define the salary expectation only in applications that are not finished', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: null,
        },
        {
          id: '2',
          company: 'Globex',
          role: 'Frontend Developer',
          status: 'REJECTED',
          salaryExpectation: null,
        },
      ]);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const open = page.querySelector<HTMLAnchorElement>(
      'a[href="/postulaciones/1/expectativa-sueldo"]',
    );
    expect(open?.textContent).toContain('Expectativa de sueldo');
    expect(page.querySelector('a[href="/postulaciones/2/expectativa-sueldo"]')).toBeNull();
  });

  it('shows what the person asks for when the application has a salary expectation', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: { amount: 2500000, currency: 'CLP', basis: 'NET' },
        },
      ]);
    await fixture.whenStable();

    const item = (fixture.nativeElement as HTMLElement).querySelector('tbody tr')!;
    expect(item.textContent).toContain('Pide $2.500.000 CLP líquido');
  });

  it('shows the gross basis when the salary expectation is gross', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: { amount: 3500000, currency: 'USD', basis: 'GROSS' },
        },
      ]);
    await fixture.whenStable();

    const item = (fixture.nativeElement as HTMLElement).querySelector('tbody tr')!;
    expect(item.textContent).toContain('Pide $3.500.000 USD bruto');
  });

  it('does not say what the person asks for when there is no salary expectation', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: null,
        },
      ]);
    await fixture.whenStable();

    expect(
      (fixture.nativeElement as HTMLElement).querySelector('tbody tr')!.textContent,
    ).not.toContain('Pide');
  });

  it('offers to register the submission only in interested applications', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: null,
        },
        {
          id: '2',
          company: 'Globex',
          role: 'Frontend Developer',
          status: 'SUBMITTED',
          salaryExpectation: null,
        },
      ]);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const open = page.querySelector<HTMLAnchorElement>('a[href="/postulaciones/1/envio"]');
    expect(open?.textContent).toContain('Registrar envío');
    expect(page.querySelector('a[href="/postulaciones/2/envio"]')).toBeNull();
  });

  it('offers to close only interested and submitted applications', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: null,
        },
        {
          id: '2',
          company: 'Globex',
          role: 'Frontend Developer',
          status: 'SUBMITTED',
          salaryExpectation: null,
        },
        { id: '3', company: 'Initech', role: 'QA', status: 'CLOSED', salaryExpectation: null },
        {
          id: '4',
          company: 'Umbrella',
          role: 'DevOps',
          status: 'IN_PROGRESS',
          salaryExpectation: null,
        },
      ]);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    expect(
      page.querySelector<HTMLAnchorElement>('a[href="/postulaciones/1/cierre"]')?.textContent,
    ).toContain('Cerrar');
    expect(page.querySelector('a[href="/postulaciones/2/cierre"]')).not.toBeNull();
    expect(page.querySelector('a[href="/postulaciones/3/cierre"]')).toBeNull();
    expect(page.querySelector('a[href="/postulaciones/4/cierre"]')).toBeNull();
  });

  it('shows one section per status, titled with the status and how many applications it has', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([
        {
          id: '1',
          company: 'Acme',
          role: 'Backend Developer',
          status: 'INTERESTED',
          salaryExpectation: null,
        },
        {
          id: '2',
          company: 'Globex',
          role: 'Frontend Developer',
          status: 'SUBMITTED',
          salaryExpectation: null,
        },
        { id: '3', company: 'Initech', role: 'QA', status: 'INTERESTED', salaryExpectation: null },
      ]);
    await fixture.whenStable();

    const sections = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('section'));
    const titleOf = (section: Element) =>
      document.getElementById(section.getAttribute('aria-labelledby')!)?.textContent?.trim() ??
      section.querySelector(`#${section.getAttribute('aria-labelledby')}`)?.textContent?.trim();
    expect(sections.map(titleOf)).toEqual(['Interesado (2)', 'Enviada (1)']);
    expect(sections[0].textContent).toContain('Backend Developer · Acme');
    expect(sections[0].textContent).toContain('QA · Initech');
    expect(sections[1].textContent).toContain('Frontend Developer · Globex');
  });

  it('shows no sections when there are no applications', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController).expectOne('/api/applications').flush([]);
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).querySelectorAll('section')).toHaveLength(0);
  });
});
