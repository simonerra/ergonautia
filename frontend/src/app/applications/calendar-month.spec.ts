import { ApplicationSummary } from './applications.service';
import { monthWeeks, submissionsByDay, toIsoDate } from './calendar-month';

function application(id: string, company: string, submittedOn: string | null): ApplicationSummary {
  return {
    id,
    company,
    role: 'Backend Developer',
    status: submittedOn ? 'SUBMITTED' : 'INTERESTED',
    salaryExpectation: null,
    submission: submittedOn ? { submittedOn, channel: 'LinkedIn' } : null,
  };
}

describe('monthWeeks', () => {
  it('starts each week on Monday, with empty cells before the first day', () => {
    // December 2026 starts on a Tuesday.
    const weeks = monthWeeks(2026, 12);

    expect(weeks[0][0]).toBeNull();
    expect(weeks[0][1]).toEqual({ date: '2026-12-01', day: 1 });
    expect(weeks[0][6]).toEqual({ date: '2026-12-06', day: 6 });
  });

  it('has every day of the month, in weeks of seven cells', () => {
    const weeks = monthWeeks(2026, 12);
    const days = weeks.flat().filter((cell) => cell !== null);

    expect(weeks.every((week) => week.length === 7)).toBe(true);
    expect(days).toHaveLength(31);
    expect(days.at(-1)).toEqual({ date: '2026-12-31', day: 31 });
  });

  it('needs no empty cell when the month starts on Monday', () => {
    // June 2026 starts on a Monday.
    expect(monthWeeks(2026, 6)[0][0]).toEqual({ date: '2026-06-01', day: 1 });
  });
});

describe('submissionsByDay', () => {
  it('puts each submitted application on the day it was sent', () => {
    const byDay = submissionsByDay([application('1', 'Acme', '2026-12-07')], 2026, 12);

    expect(byDay.get('2026-12-07')?.map((a: ApplicationSummary) => a.company)).toEqual(['Acme']);
  });

  it('leaves out applications that were not sent and those sent in another month', () => {
    const byDay = submissionsByDay(
      [application('1', 'Initech', null), application('2', 'Acme', '2026-11-07')],
      2026,
      12,
    );

    expect(byDay.size).toBe(0);
  });

  it('keeps every submission of the same day, one per application', () => {
    const byDay = submissionsByDay(
      [application('1', 'Acme', '2026-12-07'), application('2', 'Acme', '2026-12-07')],
      2026,
      12,
    );

    expect(byDay.get('2026-12-07')).toHaveLength(2);
  });
});

describe('toIsoDate', () => {
  it('writes the local date as yyyy-MM-dd, without moving it through UTC', () => {
    // 23:30 local time on December 7: in UTC it may already be the 8th.
    expect(toIsoDate(new Date(2026, 11, 7, 23, 30))).toBe('2026-12-07');
    expect(toIsoDate(new Date(2026, 0, 5))).toBe('2026-01-05');
  });
});
