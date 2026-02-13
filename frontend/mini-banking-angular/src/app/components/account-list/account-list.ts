
import { Component, signal, afterNextRender } from '@angular/core'; // Import signal
import { HttpClient } from '@angular/common/http';


export interface Account {
  accountNumber: string;
  balance: number;
}

@Component({
  selector: 'app-account-list',
  templateUrl: './account-list.html',
  styleUrls: ['./account-list.css']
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
}
