import { Component, OnInit } from '@angular/core';
import { AuthService } from '../services/auth';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.html',
  styleUrls: ['./login.css'],
  standalone: true,
  imports: [FormsModule]
})
export class LoginComponent implements OnInit {
  message: string | null = null;
  username = '';
  password = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params  => {
      this.message = params.get('message');
    });
    if (!this.message) this.message = history.state?.['message'] ?? null;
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
              this.router.navigate(['/admin']);
            } else {
              this.router.navigate(['/accounts']);
            }
          },
          error: () => this.router.navigate(['/login'], { state: { message: 'Session Error' } })
        });
      },
      error: () => {
        this.router.navigate(['/login'], { state: { message: 'Invalid Credentials' } });
      }
    });
  }

}
