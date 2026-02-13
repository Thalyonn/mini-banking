import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { EMPTY, catchError, throwError } from 'rxjs';
import { ToastService } from '../core/toast';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const toast = inject(ToastService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      //don't redirect on the auth check itself
      if (req.url.includes('/api/users/me')) return throwError(() => error);

      if (error.status === 401) {
        router.navigate(['/signin'], {
           state: { message: 'Session Expired. Please log in again.' }
         });
        // Immediately return; no need to re-throw error, just redirect
        return EMPTY;
      }
      if (error.status === 403) {
        router.navigate(['/signin'], {
          state: { message: 'Unauthorized Access.' }
        });
        // Same here
        return EMPTY;
      }

      const message = error?.error?.error || error?.error?.message || 'Internal Server Error';
      toast.showError(message);

      return throwError(() => error);
    })
  );
};
