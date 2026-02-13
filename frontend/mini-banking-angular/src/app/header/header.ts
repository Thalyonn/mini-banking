import { Component, afterNextRender } from '@angular/core';
import { AuthService } from '../services/auth';
import { Router, RouterLink } from '@angular/router'; // Ensure RouterLink is here if standalone

@Component({
  selector: 'app-header',
  standalone: true, // Add this if you aren't using NgModules
  imports: [RouterLink], // Add this if you aren't using NgModules
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class HeaderComponent {
  // 1. Define the property type first
  isLoggedIn;

  constructor(private auth: AuthService, private router: Router) {
    // 2. Assign it here, AFTER 'auth' is injected and available
    this.isLoggedIn = this.auth.isAuthenticated;

    afterNextRender(() => {
      this.auth.checkAuthStatus().subscribe();
    });
  }

  onLogout(): void {
    this.auth.logout().subscribe({
      next: () => this.router.navigate(['/login']),
      error: (err) => console.error('Logout failed', err)
    });
  }
}
