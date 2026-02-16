import { Component, afterNextRender } from '@angular/core';
import { AuthService } from '../services/auth';
import { Router, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';

@Component({
  selector: 'app-header',
  standalone: true, 
  imports: [RouterLink], 
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class HeaderComponent {
  isLoggedIn;
  userRole;

  constructor(private auth: AuthService, private router: Router) {
    this.isLoggedIn = this.auth.isAuthenticated;
    this.userRole = this.auth.userRole;

    afterNextRender(() => {
      this.auth.checkAuthStatus().subscribe();
    });
  }

  onLogout(): void {
    this.auth.logout().pipe(
        switchMap(() => this.auth.checkAuthStatus())
      ).subscribe({
      next: () => this.router.navigate(['/login']),
      error: (err) => console.error('Logout failed', err)
    });
  }
}
