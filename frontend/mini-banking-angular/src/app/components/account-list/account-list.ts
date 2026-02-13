import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { filter, take } from 'rxjs/operators';
import { Observable } from 'rxjs';
import { AuthService } from '../../services/auth';

export interface Account {
  accountNumber: string;
  balance: number;
}

@Component({
  selector: 'app-account-list',
  templateUrl: './account-list.html',
  styleUrls: ['./account-list.css']
})
export class AccountListComponent implements OnInit {
  private componentUrl = '/api/accounts';
  accounts: Account[] = [];
  error = '';

  constructor(private http: HttpClient, private authService: AuthService) {}

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.http.get<Account[]>(this.componentUrl, { withCredentials: true })
      .subscribe({
        next: data => this.accounts = data,
        error: () => {
          console.error('Failed to load accounts');
          this.error = 'Could not load accounts';
        }
      });
  }

  createAccount(): void {
    this.http.post<Account>(this.componentUrl, {}, { withCredentials: true })
      .subscribe({
        next: newAcc => {
          this.accounts.push(newAcc);
          this.loadAccounts();
        },
        error: () => {
          console.error('Failed to create account');
          this.error = 'Could not create account';
        }
      });
  }
}
