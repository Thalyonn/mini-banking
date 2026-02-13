import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';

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
  imports: [CommonModule],

  templateUrl: './transaction-history.html',
  styleUrls: ['./transaction-history.css']

})
export class TransactionComponent implements OnInit {
  private componentUrl = '/api/transactions';
  transactions: Transaction[] = [];
  error='';

    constructor(private http: HttpClient) {}

     ngOnInit(): void {
        this.loadTransactions();
      }

    loadTransactions(): void {
        this.http.get<Transaction[]>(this.componentUrl, { withCredentials: true })
          .subscribe({
            next: data => this.transactions= data,
            error: () => {
              console.error('Failed to load transactions');
              this.error = 'Could not load transactions';
            }
          });
      }



}
