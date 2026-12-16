import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { companyColor } from '../../shared/company-color';
import { TODAY } from '../../shared/today';
import { ApplicationSummary, ApplicationsService } from '../applications.service';
import {
  CalendarDay,
  MONTH_NAMES,
  WEEKDAY_NAMES,
  monthWeeks,
  submissionsByDay,
  toIsoDate,
} from '../calendar-month';

/** How many companies a day shows before «+N». */
const VISIBLE_CHIPS = 3;

/** The submissions of one company on the chosen day. */
interface DayGroup {
  company: string;
  applications: ApplicationSummary[];
}

/** The home page: a month with the submissions of the applications on their days. */
@Component({
  selector: 'app-applications-calendar-page',
  imports: [RouterLink],
  templateUrl: './applications-calendar-page.html',
  styleUrl: './applications-calendar-page.css',
})
export class ApplicationsCalendarPage {
  private readonly today = inject(TODAY)();
  private readonly applications = toSignal(inject(ApplicationsService).list(), {
    initialValue: [],
  });

  protected readonly todayDate = toIsoDate(this.today);
  protected readonly weekdays = WEEKDAY_NAMES;
  protected readonly visibleChips = VISIBLE_CHIPS;
  protected readonly color = companyColor;

  /** The month on screen: year and month (1 to 12). */
  protected readonly month = signal({
    year: this.today.getFullYear(),
    month: this.today.getMonth() + 1,
  });
  protected readonly selected = signal<CalendarDay | null>({
    date: this.todayDate,
    day: this.today.getDate(),
  });

  protected readonly title = computed(
    () => `${MONTH_NAMES[this.month().month - 1]} ${this.month().year}`,
  );
  protected readonly weeks = computed(() => monthWeeks(this.month().year, this.month().month));
  private readonly byDay = computed(() =>
    submissionsByDay(this.applications(), this.month().year, this.month().month),
  );

  protected readonly selectedTitle = computed(() => {
    const day = this.selected();
    if (!day) {
      return '';
    }
    const date = `${day.day} de ${MONTH_NAMES[this.month().month - 1].toLowerCase()}`;
    return day.date === this.todayDate ? `Hoy, ${date}` : date;
  });

  protected readonly selectedGroups = computed<DayGroup[]>(() => {
    const day = this.selected();
    const groups: DayGroup[] = [];
    for (const application of day ? this.submissionsOn(day.date) : []) {
      const group = groups.find((g) => g.company === application.company);
      if (group) {
        group.applications.push(application);
      } else {
        groups.push({ company: application.company, applications: [application] });
      }
    }
    return groups;
  });

  protected submissionsOn(date: string): ApplicationSummary[] {
    return this.byDay().get(date) ?? [];
  }

  protected select(day: CalendarDay): void {
    this.selected.set(day);
  }

  protected previousMonth(): void {
    this.moveMonth(-1);
  }

  protected nextMonth(): void {
    this.moveMonth(1);
  }

  protected goToToday(): void {
    this.month.set({ year: this.today.getFullYear(), month: this.today.getMonth() + 1 });
    this.selected.set({ date: this.todayDate, day: this.today.getDate() });
  }

  private moveMonth(step: number): void {
    const { year, month } = this.month();
    const index = year * 12 + (month - 1) + step;
    this.month.set({ year: Math.floor(index / 12), month: (index % 12) + 1 });
    this.selected.set(null);
  }
}
