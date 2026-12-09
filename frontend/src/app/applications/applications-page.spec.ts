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

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Aún no hay postulaciones');
  });

  it('shows each application with its status in Spanish', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications')
      .flush([{ id: '1', company: 'Acme', role: 'Backend Developer', status: 'INTERESTED' }]);
    await fixture.whenStable();

    const item = (fixture.nativeElement as HTMLElement).querySelector('li')!;
    expect(item.textContent).toContain('Backend Developer · Acme');
    expect(item.textContent).toContain('Interesado');
    expect(item.textContent).not.toContain('INTERESTED');
  });

  it('links to the form to register a job posting', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController).expectOne('/api/applications').flush([]);
    await fixture.whenStable();

    const link = (fixture.nativeElement as HTMLElement).querySelector<HTMLAnchorElement>('a[href="/avisos/nuevo"]');
    expect(link?.textContent).toContain('Registrar aviso');
  });
});
