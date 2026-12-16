import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { RegisterJobPostingPage } from './register-job-posting-page';

describe('RegisterJobPostingPage', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RegisterJobPostingPage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
  });

  async function render() {
    const fixture = TestBed.createComponent(RegisterJobPostingPage);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const type = async (label: string, value: string) => {
      const field = page.querySelector<HTMLInputElement>(`[aria-label="${label}"]`)!;
      field.value = value;
      field.dispatchEvent(new Event('input'));
      await fixture.whenStable();
    };
    const submit = async () => {
      page.querySelector('form')!.dispatchEvent(new Event('submit'));
      await fixture.whenStable();
    };
    return { fixture, page, type, submit };
  }

  it('does not send a job posting without company or role', async () => {
    const { page, type, submit } = await render();

    await type('Empresa', 'Acme');
    await type('Cargo', '   ');
    await submit();

    expect(page.querySelector<HTMLButtonElement>('button[type="submit"]')!.disabled).toBe(true);
    TestBed.inject(HttpTestingController).expectNone('/api/job-postings');
  });

  it('sends the job posting and goes back to the list', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { type, submit } = await render();

    await type('Empresa', 'Acme');
    await type('Cargo', 'Backend Developer');
    await type('Enlace', 'https://acme.com/empleos/42');
    await submit();

    const request = TestBed.inject(HttpTestingController).expectOne('/api/job-postings');
    expect(request.request.body).toEqual({
      company: 'Acme',
      role: 'Backend Developer',
      url: 'https://acme.com/empleos/42',
      description: '',
    });
    request.flush({ id: '42' }, { status: 201, statusText: 'Created' });
    expect(navigate).toHaveBeenCalledWith('/postulaciones');
  });

  it('shows why the API rejected the job posting and stays on the form', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const { fixture, page, type, submit } = await render();

    await type('Empresa', 'Acme');
    await type('Cargo', 'Backend Developer');
    await type('Enlace', 'acme empleos');
    await submit();
    TestBed.inject(HttpTestingController)
      .expectOne('/api/job-postings')
      .flush(
        { status: 400, title: 'Aviso inválido', detail: 'El enlace no es válido' },
        { status: 400, statusText: 'Bad Request' },
      );
    await fixture.whenStable();

    expect(page.querySelector('[role="alert"]')?.textContent).toContain('El enlace no es válido');
    expect(navigate).not.toHaveBeenCalled();
  });
});
