import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ToastService } from '../core/toast';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const toast = inject(ToastService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      //don't redirect on the auth check itself
      if (req.url.includes('/api/users/me')) return throwError(() => error);

      if (error.status === 401) router.navigate(['/signin']);
      if (error.status === 403) router.navigate(['/signin']);

      const message = error?.error?.error || error?.error?.message || 'Internal Server Error';
      toast.showError(message);

      return throwError(() => error);
    })
  );
};
