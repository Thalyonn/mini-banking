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
}
export interface Account{
  accountNumber:string;
  }

@Component({
  selector: 'admin-transaction-history',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './admin-transaction-history.html',
  styleUrls: ['./admin-transaction-history.css']

})

export class TransactionAdminComponent implements OnInit {
  private componentUrl = '/api/transactions/admin';
  transactions: Transaction[] = [];
  currentPage: number = 0;
  totalPages: number = 0;
  pageSize: number = 6;
  error='';
  private searchAccountNumber: string = '';

  private handleData(data: any,filtered=false) {
      const selectedAccount = this.accountForm.value.selectedAccount;
      this.transactions = data.content;

      this.totalPages = data.totalPages;
      this.currentPage = data.number;

      this.cdr.detectChanges();
      console.log('Updated Transactions:', this.transactions);
    }
    constructor(private http: HttpClient,private cdr: ChangeDetectorRef) {}
    accountForm = new FormGroup({
      selectedAccount: new FormControl('') // Initialize the control
    });
    ngOnInit(): void {

      this.loadTransactions();
     }

    loadTransactions(page: number = 0): void {
      const params = { page: page.toString(), size: this.pageSize.toString() };
      this.http.get<Transaction[]>(`${this.componentUrl}`, {params, withCredentials: true })
         .subscribe({
           next: data => this.handleData(data),
           error: () => {
             console.error('Failed to load transactions');
             this.error = 'Could not load transactions';
             this.cdr.markForCheck();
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
              this.http.get<Transaction[]>(`/api/transactions/acct/${accountNumber}`, { withCredentials: true })
              .subscribe({
                next: data =>this.handleData(data),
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

