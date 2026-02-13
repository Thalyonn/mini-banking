import { Component, OnInit } from '@angular/core';
import { AccountService, Account, AccountResponse, AccountsResponse } from '../../services/account';
import { HttpClient } from '@angular/common/http';
import { CurrencyPipe } from '@angular/common';

@Component({
  selector: 'app-account-list',
  templateUrl: './account-list.html',
  imports: [CurrencyPipe],
  styleUrls: ['./account-list.css']
})

export class AccountListComponent implements OnInit {

  accounts: AccountResponse[] = [];
  totalPages = 0;
  currentPage = 0;
  error = '';

  constructor( private accountService: AccountService ) {}

  ngOnInit(): void {
    this.accountService.getAccounts().subscribe((data: AccountsResponse) => {
      if (Array.isArray(data)) {
        this.accounts = data; // plain list
        this.totalPages = 1;
        this.currentPage = 0;
      } else {
        this.accounts = data.content; // pageable
        this.totalPages = data.totalPages;
        this.currentPage = data.number;
      }
    });
  }
}
