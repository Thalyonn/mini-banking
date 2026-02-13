import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private loginUrl = '/login';

  isAuthenticated = signal<boolean>(false);

  constructor(private http: HttpClient) {}

//   To REMOVE: Previous AuthGuards used this

//   private sessionReadySubject = new BehaviorSubject<boolean>(false);
//   sessionReady$: Observable<boolean> = this.sessionReadySubject.asObservable();
//
//
//   markSessionReady(): void {
//     this.sessionReadySubject.next(true);
//   }
//
//   markSessionNotReady(): void {
//     this.sessionReadySubject.next(false);
//   }
//
//   isLoggedIn(): boolean {
//     return this.sessionReadySubject.value;
//   }

  //uses .tap() to set the signal to true on success
  login(username: string, password: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('username', username);
    body.set('password', password);

    return this.http.post(this.loginUrl, body.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      withCredentials: true
    }).pipe(
      tap(() => this.isAuthenticated.set(true))
    );
  }

  //checks Spring /api/users/me endpoint
  checkAuthStatus(): Observable<any> {
    return this.http.get<{authenticated: string}>('/api/users/me', { withCredentials: true })
      .pipe(
        tap(res => {
          // If Spring app says "true", set signal to true
          this.isAuthenticated.set(res.authenticated === 'true');
        })
      );
  }

  //sets signal to false on success
  logout(): Observable<any> {
    return this.http.post('/logout', {}, {
      responseType: 'text',
      withCredentials: true
    }).pipe(
      tap(() => this.isAuthenticated.set(false))
    );
  }
}
