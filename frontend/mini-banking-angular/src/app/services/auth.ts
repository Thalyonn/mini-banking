import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private loginUrl = '/login';
  
  isAuthenticated = signal<boolean>(false);
  userRole = signal<string | null>(null); 


  constructor(private http: HttpClient) {}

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
  checkAuthStatus() {
    return this.http.get<any>('/api/users/me', { withCredentials: true }).pipe(
      tap(res => {
        const isAuth = res.authenticated === 'true';
        this.isAuthenticated.set(isAuth);
        this.userRole.set(isAuth ? res.role : null);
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
