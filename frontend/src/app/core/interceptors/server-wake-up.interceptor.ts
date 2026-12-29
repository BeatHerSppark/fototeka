import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { ServerStatusService } from '@fototeka/core/services/server-status.service';
import { finalize, retry, throwError, timer } from 'rxjs';

const GATEWAY_ERRORS = [0, 502, 503, 504];
const RETRY_DELAY_MS = 4000;
const MAX_RETRIES = 30;

/** Repeats reads while the sleeping server starts. Writes are never repeated, they could run twice. */
export const serverWakeUpInterceptor: HttpInterceptorFn = (request, next) => {
  const done = inject(ServerStatusService).track();
  return next(request).pipe(
    retry({
      count: MAX_RETRIES,
      delay: (error: HttpErrorResponse) =>
        request.method === 'GET' && GATEWAY_ERRORS.includes(error.status) ? timer(RETRY_DELAY_MS) : throwError(() => error),
    }),
    finalize(done),
  );
};
