import { Component } from '@angular/core';
import { AccountService } from '../../services/account';

@Component({
  selector: 'app-transaction-form',
  templateUrl: './transaction-form.html'
})
export class TransactionFormComponent {
  accountId = 1;
  amount = 0;

  constructor(private accountService: AccountService) {}

  deposit() {
    this.accountService.deposit(this.accountId, this.amount)
      .subscribe(updated => console.log('Deposited:', updated));
  }

  withdraw() {
    this.accountService.withdraw(this.accountId, this.amount)
      .subscribe(updated => console.log('Withdrawn:', updated));
  }
}
