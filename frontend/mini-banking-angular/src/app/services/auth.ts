import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private loginUrl = '/login';
  private sessionReadySubject = new BehaviorSubject<boolean>(false);
  sessionReady$: Observable<boolean> = this.sessionReadySubject.asObservable();

  constructor(private http: HttpClient) {}

  markSessionReady(): void {
    this.sessionReadySubject.next(true);
  }

  markSessionNotReady(): void {
    this.sessionReadySubject.next(false);
  }

  isLoggedIn(): boolean {
    return this.sessionReadySubject.value;
  }

  login(username: string, password: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('username', username);
    body.set('password', password);

    return this.http.post(this.loginUrl, body.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      withCredentials: true
    });
  }

  logout() {
    return this.http.post('/logout', {}, {
      responseType: 'text',
      withCredentials: true
    })
  }
}
