import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { companyColor } from '../../shared/company-color';
import { TODAY } from '../../shared/today';
import { ApplicationSummary } from '../applications.service';
import { ApplicationsCalendarPage } from './applications-calendar-page';

function submitted(id: string, company: string, submittedOn: string): ApplicationSummary {
  return {
    id,
    company,
    role: 'Backend Developer',
    status: 'SUBMITTED',
    salaryExpectation: null,
    submission: { submittedOn, channel: 'LinkedIn' },
  };
}

describe('ApplicationsCalendarPage', () => {
  async function render(applications: ApplicationSummary[]) {
    TestBed.configureTestingModule({
      imports: [ApplicationsCalendarPage],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        // Sunday, December 13, 2026.
        { provide: TODAY, useValue: () => new Date(2026, 11, 13) },
      ],
    });
    const fixture = TestBed.createComponent(ApplicationsCalendarPage);
    TestBed.inject(HttpTestingController).expectOne('/api/applications').flush(applications);
    await fixture.whenStable();
    const element = fixture.nativeElement as HTMLElement;
    return { fixture, element };
  }

  function day(element: HTMLElement, number: number): HTMLButtonElement {
    return Array.from(element.querySelectorAll<HTMLButtonElement>('.calendar-day')).find(
      (cell) => cell.querySelector('.calendar-day-number')?.textContent?.trim() === String(number),
    )!;
  }

  function button(element: HTMLElement, name: string): HTMLButtonElement {
    return Array.from(element.querySelectorAll('button')).find(
      (b) => b.textContent?.trim() === name || b.getAttribute('aria-label') === name,
    )!;
  }

  function panel(element: HTMLElement): HTMLElement {
    return element.querySelector('aside[aria-label="Día seleccionado"]')!;
  }

  it('opens on the month of today, with today highlighted and selected', async () => {
    const { element } = await render([]);

    expect(element.querySelector('h1')?.textContent).toContain('Diciembre 2026');
    expect(day(element, 13).classList).toContain('calendar-today');
    expect(day(element, 13).getAttribute('aria-pressed')).toBe('true');
    expect(day(element, 12).classList).not.toContain('calendar-today');
  });

  it('puts the 1st under its weekday, with empty cells before it', async () => {
    const { element } = await render([]);
    const firstWeek = Array.from(element.querySelectorAll('.calendar-week')[0].children);

    // December 1, 2026 is a Tuesday: the Monday cell is empty.
    expect(firstWeek[0].classList).toContain('calendar-empty');
    expect(firstWeek[1].textContent).toContain('1');
  });

  it('shows each submission on its day, with the color of its company', async () => {
    const { element } = await render([
      submitted('1', 'Acme', '2026-12-07'),
      { ...submitted('2', 'Initech', '2026-12-07'), status: 'INTERESTED', submission: null },
    ]);

    const chip = day(element, 7).querySelector<HTMLElement>('.calendar-chip')!;
    expect(chip.textContent?.trim()).toBe('Acme');
    expect(chip.style.color).toBe(hexToRgb(companyColor('Acme').text));
    expect(element.textContent).not.toContain('Initech');
  });

  it('shows at most three companies a day, and how many more there are', async () => {
    const { element } = await render(
      ['Acme', 'Globex', 'Initech', 'Umbrella', 'Hooli'].map((company, index) =>
        submitted(String(index), company, '2026-12-07'),
      ),
    );

    expect(day(element, 7).querySelectorAll('.calendar-chip')).toHaveLength(3);
    expect(day(element, 7).querySelector('.calendar-more')?.textContent?.trim()).toBe('+2');
  });

  it('moves to the next and previous month, with no day selected', async () => {
    const { fixture, element } = await render([]);

    button(element, 'Mes siguiente').click();
    await fixture.whenStable();
    expect(element.querySelector('h1')?.textContent).toContain('Enero 2027');
    expect(panel(element).textContent).toContain('Elige un día del calendario');

    button(element, 'Mes anterior').click();
    button(element, 'Mes anterior').click();
    await fixture.whenStable();
    expect(element.querySelector('h1')?.textContent).toContain('Noviembre 2026');
  });

  it('goes back to today with «Hoy»', async () => {
    const { fixture, element } = await render([]);
    button(element, 'Mes siguiente').click();
    await fixture.whenStable();

    button(element, 'Hoy').click();
    await fixture.whenStable();

    expect(element.querySelector('h1')?.textContent).toContain('Diciembre 2026');
    expect(day(element, 13).getAttribute('aria-pressed')).toBe('true');
  });

  it('lists the submissions of the chosen day by company, each linked to its detail', async () => {
    const { fixture, element } = await render([submitted('1', 'Acme', '2026-12-07')]);

    day(element, 7).click();
    await fixture.whenStable();

    const group = panel(element).querySelector<HTMLElement>('section[aria-label="Acme"]')!;
    expect(group.textContent).toContain('Envío de la postulación');
    expect(group.textContent).toContain('Backend Developer');
    expect(group.textContent).toContain('LinkedIn');
    expect(group.querySelector('a')?.getAttribute('href')).toBe('/postulaciones/1');
  });

  it('lists every submission of the day in the panel, also those hidden behind «+N»', async () => {
    const companies = ['Acme', 'Globex', 'Initech', 'Umbrella', 'Hooli'];
    const { fixture, element } = await render(
      companies.map((company, index) => submitted(String(index), company, '2026-12-07')),
    );

    day(element, 7).click();
    await fixture.whenStable();

    expect(panel(element).querySelectorAll('a')).toHaveLength(5);
  });

  it('says so when the chosen day has no submissions', async () => {
    const { fixture, element } = await render([submitted('1', 'Acme', '2026-12-07')]);

    day(element, 8).click();
    await fixture.whenStable();

    expect(panel(element).textContent).toContain('No hay nada para este día.');
  });
});

function hexToRgb(hex: string): string {
  const [r, g, b] = [1, 3, 5].map((start) => parseInt(hex.slice(start, start + 2), 16));
  return `rgb(${r}, ${g}, ${b})`;
}
