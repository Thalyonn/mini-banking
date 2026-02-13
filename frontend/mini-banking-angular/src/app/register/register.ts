import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-register',
  imports: [FormsModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {

  username: string = '';
    password: string = '';
    message: string | null = null;

    constructor(private http: HttpClient, private router: Router) {}

    goToLogin() {
      this.router.navigate(['/signin']);
    }

    onSubmit() {
      const payload = { username: this.username, password: this.password };

      this.http.post('/api/users/register', payload, { withCredentials: true }).subscribe({
        next: () => {
          this.message = 'Registration successful!';
          this.username = '';
          this.password = '';
          this.router.navigate(['/signin']);
        },
        error: (err) => {
          if (err.error && err.error.message) {
            this.message = err.error.message;
          } else {
            this.message = 'Registration failed. Please try again.';
          }
        }
      });
    }
}
