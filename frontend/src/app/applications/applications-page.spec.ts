import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ApplicationsPage } from './applications-page';

describe('ApplicationsPage', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ApplicationsPage],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
  });

  it('shows an empty state when there are no applications', async () => {
    const fixture = TestBed.createComponent(ApplicationsPage);
    TestBed.inject(HttpTestingController).expectOne('/api/applications').flush([]);
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Aún no hay postulaciones');
  });
});
