import { Component, OnInit, NgModule } from '@angular/core';
import { FormControl } from '@angular/forms';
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
  description: string
}

@Component({
  selector: 'transaction-history',
  imports: [CommonModule, ReactiveFormsModule],
  standalone: true, // If this is true...
  templateUrl: './transaction-history.html',
  styleUrls: ['./transaction-history.css']

})

export class TransactionComponent implements OnInit {
  private componentUrl = '/api/transactions';
  transactions: Transaction[] = [];
  error='';
  searchAccountNumber: string = '';

  private handleData(data: any) {
      this.transactions = data.content || data;
      this.cdr.detectChanges();
      console.log('Updated Transactions:', this.transactions);
    }
    constructor(private http: HttpClient,private cdr: ChangeDetectorRef) {}

     ngOnInit(): void {
        this.loadTransactions();
      }

    loadTransactions(): void {
        this.http.get<Transaction[]>(`${this.componentUrl}/user`, { withCredentials: true })
          .subscribe({
            next: data => this.handleData(data),
            error: () => {
              console.error('Failed to load transactions');
              this.error = 'Could not load transactions';
            }
          });
      }
    accountControl = new FormControl('');

    getByAccount(event?: Event): void {
      if (event) {
          event.preventDefault(); // Stop the page from refreshing
        }
      console.log("getByAccount")
      const accountNumber = this.accountControl.value;
      if (!accountNumber) return;
          this.http.get<Transaction[]>(`${this.componentUrl}/acct/${accountNumber}`, { withCredentials: true })
          .subscribe({
            next: data =>this.handleData(data),
            error: () => {
              console.error('Failed to load transactions');
              this.error = 'Could not load transactions';
            }
          });
      }
}
