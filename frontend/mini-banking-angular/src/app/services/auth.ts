import { Injectable, signal, inject, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { tap, Observable, of, catchError } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private platformId = inject(PLATFORM_ID);
  
  isAuthenticated = signal<boolean>(false);
  userRole = signal<string | null>(null); // CRITICAL: Start as null

  checkAuthStatus(): Observable<any> {
    if (!isPlatformBrowser(this.platformId)) return of(null);

    return this.http.get<any>('/api/users/me', { withCredentials: true }).pipe(
      tap(res => {
        const isAuth = res.authenticated === 'true';
        this.isAuthenticated.set(isAuth);
        this.userRole.set(isAuth ? res.role : 'GUEST'); // Use 'GUEST' if not auth'd
      }),
      catchError(() => {
        this.isAuthenticated.set(false);
        this.userRole.set('GUEST'); 
        return of(null);
      })
    );
  }

  login(username: string, password: string): Observable<any> {
    const body = new URLSearchParams({ username, password });
    return this.http.post('/login', body.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      withCredentials: true
    });
  }

  logout() {
    return this.http.post('/logout', {}, { withCredentials: true }).pipe(
      tap(() => {
        this.isAuthenticated.set(false);
        this.userRole.set(null);
      })
    );
  }
}
