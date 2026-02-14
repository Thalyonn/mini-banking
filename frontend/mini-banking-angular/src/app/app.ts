import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { AccountService, Account } from './services/account';
import { HeaderComponent } from './header/header';
//import { TransactionService, Transaction } from './services/transaction';
import { ToastService } from './core/toast';

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrls: ['./app.css'],
  standalone: true,
  imports: [CommonModule, RouterOutlet, HeaderComponent]
})
export class App {

  constructor(public toast: ToastService) {}

}
