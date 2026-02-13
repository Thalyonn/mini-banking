import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Transaction {
  transactionId:number;
  amount: number;
  senderAccount: string;
  receiverAccount: string;
  timestamp: string;
  description: string
}
@Injectable({
  providedIn: 'root'
})
export class TransactionService {
    private baseUrl = '/api/transactions'; // relative path to Spring Boot
    constructor(private http: HttpClient) {}

    transactionByUser(){
      return this.http.get<Transaction[]>(`${this.baseUrl}/user`, { withCredentials: true });    }

      transactionByAcct(accountNumber: number){
            return this.http.get<Transaction[]>(`${this.baseUrl}/acct/${accountNumber}`, { withCredentials: true });    }
 }
