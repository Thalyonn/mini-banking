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
    
    transactionByUser(id: number){
    return this.http.get<Transaction[]>(this.baseUrl, { withCredentials: true });    }
 }
