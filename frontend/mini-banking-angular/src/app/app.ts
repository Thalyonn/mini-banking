import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { AccountService, Account } from './services/account';
import { HeaderComponent } from './header/header';


@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrls: ['./app.css'],
  standalone: true,
  imports: [CommonModule, RouterOutlet, HeaderComponent]
})
export class App implements OnInit {
  accounts: Account[] = [];

  constructor(private accountService: AccountService) {}

  ngOnInit() {
//     this.accountService.getAccounts().subscribe(data => {
//       this.accounts = data;
//     });
  }
}
