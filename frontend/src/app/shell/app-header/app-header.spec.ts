import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AppHeader } from './app-header';

@Component({ template: '' })
class EmptyPage {}

describe('AppHeader', () => {
  async function render() {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: '', component: EmptyPage },
          { path: 'postulaciones', component: EmptyPage },
          { path: 'avisos/nuevo', component: EmptyPage },
          { path: 'postulaciones/:id', component: EmptyPage },
        ]),
      ],
    });
    const fixture = TestBed.createComponent(AppHeader);
    await fixture.whenStable();
    return {
      fixture,
      element: fixture.nativeElement as HTMLElement,
      router: TestBed.inject(Router),
    };
  }

  function link(element: HTMLElement, text: string): HTMLAnchorElement | undefined {
    return Array.from(element.querySelectorAll('a')).find((a) => a.textContent?.trim() === text);
  }

  function newButton(element: HTMLElement): HTMLButtonElement {
    return Array.from(element.querySelectorAll('button')).find(
      (b) => b.textContent?.trim() === '+ Nueva',
    )!;
  }

  it('shows the logo, the links to Calendario and Postulaciones and the «+ Nueva» button', async () => {
    const { element } = await render();

    expect(link(element, 'Ergonautia')).toBeDefined();
    expect(link(element, 'Calendario')).toBeDefined();
    expect(link(element, 'Postulaciones')).toBeDefined();
    expect(newButton(element)).toBeDefined();
  });

  it('does not link to pages that do not exist yet', async () => {
    const { element } = await render();

    for (const name of ['Avisos', 'Documentos', 'Configuración']) {
      expect(link(element, name)).toBeUndefined();
    }
  });

  it('takes the logo and Calendario to the calendar, the home page', async () => {
    const { fixture, element, router } = await render();
    await router.navigateByUrl('/postulaciones/42');

    link(element, 'Ergonautia')!.click();
    await fixture.whenStable();
    expect(router.url).toBe('/');

    await router.navigateByUrl('/postulaciones');
    link(element, 'Calendario')!.click();
    await fixture.whenStable();
    expect(router.url).toBe('/');
  });

  it('takes Postulaciones to the list', async () => {
    const { fixture, element, router } = await render();
    await router.navigateByUrl('/avisos/nuevo');

    link(element, 'Postulaciones')!.click();
    await fixture.whenStable();

    expect(router.url).toBe('/postulaciones');
  });

  it('opens and closes the «+ Nueva» menu', async () => {
    const { fixture, element } = await render();
    expect(link(element, 'Registrar aviso')).toBeUndefined();

    newButton(element).click();
    await fixture.whenStable();
    expect(link(element, 'Registrar aviso')).toBeDefined();
    expect(newButton(element).getAttribute('aria-expanded')).toBe('true');

    newButton(element).click();
    await fixture.whenStable();
    expect(link(element, 'Registrar aviso')).toBeUndefined();
  });

  it('takes «Registrar aviso» to the form and closes the menu', async () => {
    const { fixture, element, router } = await render();
    newButton(element).click();
    await fixture.whenStable();

    link(element, 'Registrar aviso')!.click();
    await fixture.whenStable();

    expect(router.url).toBe('/avisos/nuevo');
    expect(link(element, 'Registrar aviso')).toBeUndefined();
  });
});
