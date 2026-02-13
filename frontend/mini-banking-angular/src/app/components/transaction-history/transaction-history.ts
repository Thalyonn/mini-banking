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
  headerText: string = 'Transaction History for all Accounts!';
  transactions: Transaction[] = [];
  currentPage: number = 0;
  totalPages: number = 0;
  pageSize: number = 5;
  error='';
  private searchAccountNumber: string = '';

  private handleData(data: any,filtered=false) {
      this.transactions = data.content;
      this.totalPages = data.totalPages;
      this.currentPage = data.number;
      if (filtered)
        this.headerText = "Your Account Transaction History"
      this.cdr.detectChanges();
      console.log('Updated Transactions:', this.transactions);
    }
    constructor(private http: HttpClient,private cdr: ChangeDetectorRef) {}

    ngOnInit(): void {
      this.loadTransactions();
     }

    loadTransactions(page: number = 0): void {
      const params = { page: page.toString(), size: this.pageSize.toString() };
      this.http.get<Transaction[]>(`${this.componentUrl}/user`, {params, withCredentials: true })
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
      const accountNumber = this.accountControl.value;
      if (!accountNumber) return;
      this.http.get<Transaction[]>(`${this.componentUrl}/acct/${accountNumber}`, { withCredentials: true })
        .subscribe({
          next: data =>this.handleData(data,true),
          error: () => {
            console.error('Failed to load transactions');
            this.error = 'Could not load transactions';
          }
        });
      }
    goToPage(page: number): void {
        if (page >= 0 && page < this.totalPages) {
          this.loadTransactions(page);
        }
      }
    }

