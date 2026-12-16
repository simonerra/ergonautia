import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { CloseApplicationPage } from './close-application-page';

describe('CloseApplicationPage', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [CloseApplicationPage],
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
    const fixture = TestBed.createComponent(CloseApplicationPage);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const choose = async (value: string) => {
      const field = page.querySelector<HTMLSelectElement>('[aria-label="Motivo de cierre"]')!;
      field.value = value;
      field.dispatchEvent(new Event('change'));
      await fixture.whenStable();
    };
    const submit = async () => {
      page.querySelector('form')!.dispatchEvent(new Event('submit'));
      await fixture.whenStable();
    };
    return { fixture, page, choose, submit };
  }

  it('offers the two closing reasons in Spanish', async () => {
    const { page } = await render();

    const options = Array.from(page.querySelectorAll('[aria-label="Motivo de cierre"] option')).map(
      (option) => option.textContent?.trim(),
    );
    expect(options).toEqual(['Elige…', 'Sin respuesta', 'Ya no me interesa']);
  });

  it('does not close the application without a reason', async () => {
    const { page, submit } = await render();

    await submit();

    expect(page.querySelector<HTMLButtonElement>('button[type="submit"]')!.disabled).toBe(true);
    TestBed.inject(HttpTestingController).expectNone('/api/applications/42/closure');
  });

  it('closes the application and goes back to the list', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { choose, submit } = await render();

    await choose('NOT_INTERESTED');
    await submit();

    const request = TestBed.inject(HttpTestingController).expectOne('/api/applications/42/closure');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ reason: 'NOT_INTERESTED' });
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(navigate).toHaveBeenCalledWith('/postulaciones');
  });

  it('shows why the API rejected the closing and stays on the form', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { fixture, page, choose, submit } = await render();

    await choose('NO_RESPONSE');
    await submit();
    TestBed.inject(HttpTestingController)
      .expectOne('/api/applications/42/closure')
      .flush(
        { status: 409, title: 'Acción no permitida', detail: 'La postulación está terminada' },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();

    expect(page.querySelector('[role="alert"]')?.textContent).toContain(
      'La postulación está terminada',
    );
    expect(navigate).not.toHaveBeenCalled();
  });
});
