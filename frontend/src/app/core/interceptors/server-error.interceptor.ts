import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { ErrorResponse } from '@fototeka/data-access/common';
import { ToastService } from '@fototeka/core/services/toast.service';
import { AuthStore } from '@fototeka/core/stores/auth.store';
import { catchError, throwError } from 'rxjs';

/** Shows what went wrong, and signs out when the session has expired. */
export const serverErrorInterceptor: HttpInterceptorFn = (request, next) => {
  const toast = inject(ToastService);
  const auth = inject(AuthStore);
  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      const message = (error.error as ErrorResponse | null)?.message;
      if (error.status === 401 && !message && auth.isSignedIn()) {
        auth.clearSession();
        toast.error('Your session has expired. Please sign in again.');
      } else {
        toast.error(message ?? 'Something went wrong. Please try again.');
      }
      return throwError(() => error);
    }),
  );
};
