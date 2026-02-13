import { Component, OnInit } from '@angular/core';
import { AccountService, Account } from '../../services/account';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-account-list',
  templateUrl: './account-list.html'
})
export class AccountListComponent implements OnInit {
  private componentUrl = '/api/accounts';
  accounts: Account[] = [];
  error = '';

  constructor(
    private accountService: AccountService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.http.get<any[]>(this.componentUrl,
      { withCredentials: true }
    ).subscribe({
      next: data => this.accounts = data,
      error: (err: any) => {
        console.error('Failed to load accounts');
        this.error = 'Could not load accounts';
      }
    });
  }

//   ngOnInit() {
//     this.accountService.getAccounts().subscribe(data => {
//       this.accounts = data;
//     });
//   }
}
