import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { EMPTY, catchError, throwError } from 'rxjs';

export const authInterceptor:
HttpInterceptorFn = (req, next) => {
  const router = inject(Router);

  return next(req).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401) {
          console.log('401 detected, redirecting');
          router.navigate(['/signin'], {
              state: { message: 'Session Expired. Please log in again.' }
            });
          return EMPTY;
        }

        if (error.status === 403) {
          console.log('403 detected, redirecting');
          router.navigate(['/signin'], {
              state: { message: 'Unauthorized Access. Requires higher privileges.' }
            });
          return EMPTY;
        }
        return throwError(() => error);
      })
    );
};
