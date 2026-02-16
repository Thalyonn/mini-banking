import { Component, OnInit, NgModule } from '@angular/core';
import { FormControl,FormGroup } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { ChangeDetectorRef } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
export interface Transaction {
  transactionId:number;
  amount: number;
  senderAccount: string;
  receiverAccount: string;
  timestamp: string;
  description: string;
  type?: 'sender' | 'receiver' | 'neutral';
}
export interface Account{
  accountNumber:string;
  }

@Component({
  selector: 'transaction-history',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './transaction-history.html',
  styleUrls: ['./transaction-history.css']

})

export class TransactionComponent implements OnInit {
  private componentUrl = '/api/transactions';
  headerText: string = 'Transaction History for All Your Accounts!';
  transactions: Transaction[] = [];
  accounts: Account[] = [] //only need account number
  currentPage: number = 0;
  totalPages: number = 0;
  pageSize: number = 4;
  error='';
  private searchAccountNumber: string = '';


private handleData(data: any,filtered=false) {
      const selectedAccount = this.accountForm.value.selectedAccount;
      this.transactions = data.content.map((t: any) => {
        if (filtered && selectedAccount) {
          const isSender = String(t.senderAccount) === String(selectedAccount);
          return {
            ...t,
            type: isSender ? 'sender' : 'receiver'
           };
        }
      else
       return{...t,
         type: 'neutral'};
      })

      this.totalPages = data.totalPages;
      this.currentPage = data.number;

      if (filtered)
        this.headerText = "Transaction History For Your Account"
      this.cdr.detectChanges();
      console.log('Updated Transactions:', this.transactions);
    }
    constructor(private http: HttpClient,private cdr: ChangeDetectorRef) {}
    accountForm = new FormGroup({
      selectedAccount: new FormControl('') // Initialize the control
    });
    ngOnInit(): void {

      this.loadTransactions();
      this.loadAccountsChoices();
     }
    loadAccountsChoices():void{
      this.http.get<Account[]>(`/api/accounts`, {withCredentials: true })
      .subscribe({
        next: data => {this.accounts = data,this.cdr.detectChanges();},
        error: () => {
          console.error('Failed to load Accounts');
          this.error = 'Could not load Accounts';
          this.cdr.markForCheck();

        }
      });
  }
    loadTransactions(page: number = 0): void {
      const params = { page: page.toString(), size: this.pageSize.toString() };
      this.http.get<Transaction[]>(`${this.componentUrl}/user`, {params, withCredentials: true })
         .subscribe({
           next: data => this.handleData(data),
           error: () => {
             console.error('Failed to load transactions');
             this.error = 'Could not load transactions';
             this.cdr.markForCheck();
           }
         });
      }
    onSubmitDrop(event?: Event): void {
      if (event) {
        event.preventDefault(); // Stop the page from refreshing
      }
      const accountNumber = this.accountForm.value.selectedAccount;
      if (accountNumber ==""){
        this.headerText = "Transaction History for All Your Accounts!";
        this.loadTransactions();

        }
      if (!accountNumber) return;
        this.http.get<Transaction[]>(`${this.componentUrl}/acct/${accountNumber}`, { withCredentials: true })
          .subscribe({
            next: data =>this.handleData(data,true),
            error: () => {
              console.error('Failed to load transactions');
              this.error = 'Could not load transactions';
              this.cdr.markForCheck();
            }
          });
        }
    goToPage(page: number): void {
        if (page >= 0 && page < this.totalPages) {
          this.loadTransactions(page);
        }
      }
    }

