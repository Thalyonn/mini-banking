
import { Component, signal, afterNextRender } from '@angular/core'; // Import signal
import { HttpClient, HttpParams } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

export interface Account {
  accountNumber: string;
  balance: number;
}

@Component({
  selector: 'app-account-list',
  templateUrl: './account-list.html',
  styleUrls: ['./account-list.css'],

  imports: [CommonModule, FormsModule]
})
export class AccountListComponent {
  private componentUrl = '/api/accounts';

  // 1. Change this to a signal
  accounts = signal<Account[]>([]);
  error = signal('');

  constructor(private http: HttpClient) {
    afterNextRender(() => {
      this.loadAccounts();
    });
  }

  loadAccounts(): void {
    this.http.get<Account[]>(this.componentUrl, { withCredentials: true })
      .subscribe({
        next: data => {
          // 2. Update the signal using .set()
          this.accounts.set(data);
          console.log('Signals updated with:', data);
        },
        error: () => this.error.set('Could not load accounts')
      });
  }

  createAccount(): void {
    this.http.post<Account>(this.componentUrl, {}, { withCredentials: true })
      .subscribe({
        next: (newAcc) => {
          // Use .update() to append the new account to the existing array signal
          this.accounts.update(currentAccounts => [...currentAccounts, newAcc]);
        },
        error: () => {
          this.error.set('Could not create account');
        }
      });
  }

  // -------------------------------------------------------------------------
  // ------------------------------- WITHDRAW --------------------------------
  // -------------------------------------------------------------------------

  showWithdrawModal = signal(false);
  selectedAccount = signal<string | null>(null);
  withdrawError = signal<string | null>(null);

  withdrawAmount!: number;
  withdrawDescription = '';

  openWithdrawModal(accountNumber: string) {
    this.selectedAccount.set(accountNumber);
    this.withdrawAmount = 0;
    this.withdrawDescription = '';
    this.withdrawError.set(null);
    this.showWithdrawModal.set(true);
  }

  closeWithdrawModal() {
    this.showWithdrawModal.set(false);
  }

  submitWithdraw() {
    const account = this.selectedAccount();

    if (!account || !this.withdrawAmount) return;

    const params = new HttpParams()
      .set('account', account)
      .set('amount', this.withdrawAmount.toString())
      .set('description', this.withdrawDescription || '');

    this.http.post('/api/transactions/withdraw', null, { params })
      .subscribe({
        next: () => {
          this.closeWithdrawModal();
          this.loadAccounts(); // refresh balances
        },
        error: (err) => {
          this.withdrawError.set('Withdraw failed. Check balance or amount.');
        }
      });
  }

  // -------------------------------------------------------------------------
  // ------------------------------- DEPOSIT ---------------------------------
  // -------------------------------------------------------------------------

  showDepositModal = signal(false);
  selectedDepositAccount = signal<string | null>(null);
  depositError = signal<string | null>(null);

  depositAmount!: number;
  depositDescription = '';

  openDepositModal(accountNumber: string) {
    this.selectedDepositAccount.set(accountNumber);
    this.depositAmount = 0;
    this.depositDescription = '';
    this.depositError.set(null);
    this.showDepositModal.set(true);
  }

  closeDepositModal() {
    this.showDepositModal.set(false);
  }

  submitDeposit() {
    const account = this.selectedDepositAccount();

    if (!account || !this.depositAmount) return;

    const params = new HttpParams()
      .set('account', account)
      .set('amount', this.depositAmount.toString())
      .set('description', this.depositDescription || '');

    this.http.post('/api/transactions/deposit', null, { params })
      .subscribe({
        next: () => {
          this.closeDepositModal();
          this.loadAccounts(); // refresh balances
        },
        error: (err) => {
          this.depositError.set('Deposit failed. Please check the amount.');
        }
      });
  }

  // -------------------------------------------------------------------------
  // ------------------------------- TRANSFER --------------------------------
  // -------------------------------------------------------------------------

  showTransferModal = signal(false);
  selectedSenderAccount = signal<string | null>(null);
  transferError = signal<string | null>(null);

  receiverAccount = '';
  transferAmount!: number;
  transferDescription = '';

  openTransferModal(senderAccount: string) {
    this.selectedSenderAccount.set(senderAccount);
    this.receiverAccount = '';
    this.transferAmount = 0;
    this.transferDescription = '';
    this.transferError.set(null);
    this.showTransferModal.set(true);
  }

  closeTransferModal() {
    this.showTransferModal.set(false);
  }

  submitTransfer() {
    const sender = this.selectedSenderAccount();

    if (!sender || !this.receiverAccount || !this.transferAmount) return;

    const params = new HttpParams()
      .set('sender', sender)
      .set('receiver', this.receiverAccount)
      .set('amount', this.transferAmount.toString())
      .set('description', this.transferDescription || '');

    this.http.post('/api/transactions/transfer', null, { params })
      .subscribe({
        next: () => {
          this.closeTransferModal();
          this.loadAccounts(); // refresh balances
        },
        error: () => {
          this.transferError.set('Transfer failed. Check balance or account number.');
        }
      });
  }
}
