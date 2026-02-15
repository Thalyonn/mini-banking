import { Component, Signal } from '@angular/core';
import { Router } from '@angular/router';
import { Message } from '../services/message';

@Component({
  selector: 'app-landing-page',
  imports: [],
  templateUrl: './landing-page.html',
  styleUrl: './landing-page.css',
})
export class LandingPage {

  message!: Signal<string | null>;

  constructor(private router: Router, private messageService: Message) {
    this.message = this.messageService.message;
    if (this.message() !== null) this.messageService.clear();
  }

  goToLogin() {
    this.router.navigate(['/signin']);
  }

  goToRegister() {
    this.router.navigate(['/register']);
  }

  // Authenticated only
  goToAccounts() {
    this.router.navigate(['/accounts']);
  }

}
