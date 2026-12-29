import { Pipe, PipeTransform } from '@angular/core';

const TIME_ZONE = 'Europe/Skopje';
const FORMATS = {
  day: new Intl.DateTimeFormat('en-GB', { timeZone: TIME_ZONE, weekday: 'short', day: 'numeric', month: 'short' }),
  date: new Intl.DateTimeFormat('en-GB', { timeZone: TIME_ZONE, day: 'numeric', month: 'short', year: 'numeric' }),
  dateTime: new Intl.DateTimeFormat('en-GB', { timeZone: TIME_ZONE, day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' }),
};

/** Dates in the store's time zone: the 14:00 shipping rule is about the clock in Skopje, not the visitor's. */
@Pipe({ name: 'storeDate' })
export class StoreDatePipe implements PipeTransform {
  transform(value: string, format: keyof typeof FORMATS): string {
    return FORMATS[format].format(new Date(value));
  }
}
