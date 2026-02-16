import { Component, Signal } from '@angular/core';
import { AuthService } from '../services/auth';
import { Message } from '../services/message';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastService } from '../core/toast'

@Component({
  selector: 'app-login',
  templateUrl: './login.html',
  styleUrls: ['../../styles.css'],
  standalone: true,
  imports: [FormsModule]
})
export class LoginComponent {
  message!: Signal<string | null>;
  username = '';
  password = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private messageService: Message,
    private toast: ToastService
  ) {
    this.message = this.messageService.message;
  }

  goToRegister() {
    this.router.navigate(['/register']);
  }

  onSubmit() {
    this.authService.login(this.username, this.password).subscribe({
      next: () => {
        this.authService.checkAuthStatus().subscribe({
          next: () => {
            const role = this.authService.userRole();

            if (role === 'ROLE_ADMIN') {
              this.toast.showSuccess('Admin login Success!');
              this.router.navigate(['/admin']);
            } else {
              this.toast.showSuccess('Login Success!');
              this.router.navigate(['/accounts']);
            }
          }
        });
      }
    });
  }

}
