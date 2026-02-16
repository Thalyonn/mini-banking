import { Component, Signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Message } from '../services/message';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-register',
  imports: [FormsModule],
  templateUrl: './register.html',
  styleUrl: '../../styles.css',
})
export class Register {

    username: string = '';
    password: string = '';
    message: Signal<string | null>;

    constructor(
      private http: HttpClient,
      private router: Router,
      private messageService: Message
    ) {
      this.message = this.messageService.message;
      if (this.message() !== null && this.message()?.toLowerCase().includes('log in')) this.messageService.clear();
    }

    goToLogin() {
      this.router.navigate(['/signin']);
    }

    onSubmit() {
      const payload = { username: this.username, password: this.password };

      this.http.post('/api/users/register', payload, { withCredentials: true }).subscribe({
        next: () => {
          this.username = '';
          this.password = '';
          this.router.navigate(['/signin']);
        }
      });
    }
}
