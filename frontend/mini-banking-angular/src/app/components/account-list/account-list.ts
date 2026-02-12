import { Component, OnInit } from '@angular/core';
import { AccountService, Account } from '../../services/account';

@Component({
  selector: 'app-account-list',
  templateUrl: './account-list.html'
})
export class AccountListComponent {
  accounts: Account[] = [];

  constructor(private accountService: AccountService) {}

//   ngOnInit() {
//     this.accountService.getAccounts().subscribe(data => {
//       this.accounts = data;
//     });
//   }
}
