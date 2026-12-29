import { HttpParams } from '@angular/common/http';

export interface PageResponse<T> {
  items: T[];
  page: number;
  totalPages: number;
  totalItems: number;
}

export interface ErrorResponse {
  message: string;
}

type ParamValue = string | number | boolean | null | undefined;

/** Leaves out empty values, so optional request parameters are simply not sent. */
export function toParams(values: Record<string, ParamValue>): HttpParams {
  return Object.entries(values).reduce(
    (params, [key, value]) =>
      value === null || value === undefined || value === '' ? params : params.set(key, value),
    new HttpParams(),
  );
}
