import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { FormActions } from './form-actions';

describe('FormActions', () => {
  async function render(disabled: boolean) {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(FormActions);
    fixture.componentRef.setInput('submitLabel', 'Guardar');
    fixture.componentRef.setInput('disabled', disabled);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the submit button with its label and a link to cancel back to the list', async () => {
    const element = await render(false);

    const submit = element.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    expect(submit.textContent?.trim()).toBe('Guardar');
    expect(submit.disabled).toBe(false);
    expect(element.querySelector('a[href="/postulaciones"]')?.textContent?.trim()).toBe('Cancelar');
  });

  it('disables the submit button while the form is invalid', async () => {
    const element = await render(true);

    expect(element.querySelector<HTMLButtonElement>('button[type="submit"]')!.disabled).toBe(true);
  });
});
