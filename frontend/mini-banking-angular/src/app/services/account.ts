import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Account {
  id: number;
  name: string;
  balance: number;
}

export interface AccountResponse {
  accountId: number;
  accountNumber: string;
  balance: number;
  userId: number;
}

// Future proofing
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export type AccountsResponse = AccountResponse[] | Page<AccountResponse>;

@Injectable({
  providedIn: 'root'
})
export class AccountService {
  private baseUrl = '/api/accounts'; // relative path to Spring Boot

  constructor(private http: HttpClient) {}

  getAccounts(): Observable<AccountsResponse> {
    return this.http.get<AccountsResponse>(this.baseUrl);
  }

  deposit(id: number, amount: number): Observable<Account> {
    const body = new URLSearchParams();
    body.set('amount', amount.toString());
    return this.http.post<Account>(`${this.baseUrl}/${id}/deposit`, body.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      withCredentials: true
    });
  }

  withdraw(id: number, amount: number): Observable<Account> {
    const body = new URLSearchParams();
    body.set('amount', amount.toString());
    return this.http.post<Account>(`${this.baseUrl}/${id}/withdraw`, body.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      withCredentials: true
    });
  }
}
