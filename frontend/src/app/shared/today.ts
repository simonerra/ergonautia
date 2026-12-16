import { InjectionToken } from '@angular/core';

/** What day it is now. Pages inject it instead of calling new Date(), so tests can fix the day. */
export const TODAY = new InjectionToken<() => Date>('TODAY', {
  providedIn: 'root',
  factory: () => () => new Date(),
});
