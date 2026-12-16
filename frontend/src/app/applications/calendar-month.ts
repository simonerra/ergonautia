import { ApplicationSummary } from './applications.service';

/** One day of the calendar grid: its date as yyyy-MM-dd and its number in the month. */
export interface CalendarDay {
  date: string;
  day: number;
}

/** A cell of the grid: a day, or null for the empty cells before the 1st and after the last day. */
export type CalendarCell = CalendarDay | null;

export const MONTH_NAMES = [
  'Enero',
  'Febrero',
  'Marzo',
  'Abril',
  'Mayo',
  'Junio',
  'Julio',
  'Agosto',
  'Septiembre',
  'Octubre',
  'Noviembre',
  'Diciembre',
];

export const WEEKDAY_NAMES = ['LUN', 'MAR', 'MIÉ', 'JUE', 'VIE', 'SÁB', 'DOM'];

/** The local date as yyyy-MM-dd. It never goes through UTC, so a date does not move to another day. */
export function toIsoDate(date: Date): string {
  return isoDate(date.getFullYear(), date.getMonth() + 1, date.getDate());
}

function isoDate(year: number, month: number, day: number): string {
  return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
}

/** The weeks of a month (1 to 12), Monday to Sunday, seven cells each. */
export function monthWeeks(year: number, month: number): CalendarCell[][] {
  const daysInMonth = new Date(year, month, 0).getDate();
  // getDay() counts from Sunday (0); the grid starts on Monday.
  const offset = (new Date(year, month - 1, 1).getDay() + 6) % 7;
  const cells: CalendarCell[] = Array.from({ length: offset }, () => null);
  for (let day = 1; day <= daysInMonth; day++) {
    cells.push({ date: isoDate(year, month, day), day });
  }
  while (cells.length % 7 !== 0) {
    cells.push(null);
  }
  const weeks: CalendarCell[][] = [];
  for (let start = 0; start < cells.length; start += 7) {
    weeks.push(cells.slice(start, start + 7));
  }
  return weeks;
}

/**
 * The applications sent in a month (1 to 12), by the day they were sent (yyyy-MM-dd). The date is
 * compared as text, so it does not move through UTC. Applications not sent yet are left out.
 */
export function submissionsByDay(
  applications: ApplicationSummary[],
  year: number,
  month: number,
): Map<string, ApplicationSummary[]> {
  const prefix = `${year}-${String(month).padStart(2, '0')}-`;
  const byDay = new Map<string, ApplicationSummary[]>();
  for (const application of applications) {
    const date = application.submission?.submittedOn;
    if (date?.startsWith(prefix)) {
      byDay.set(date, [...(byDay.get(date) ?? []), application]);
    }
  }
  return byDay;
}
