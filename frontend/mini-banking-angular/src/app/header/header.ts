import { Component } from '@angular/core';

import { Router } from '@angular/router';

import { AuthService } from '../services/auth';

@Component({
  selector: 'app-header',
  templateUrl: './header.html',
  styleUrls: ['./header.css']
})

export class HeaderComponent {

  constructor(private authService: AuthService, private router: Router) {}

  onLogout(): void {
    this.authService.logout().subscribe({
      next: () => {
        this.authService.markSessionNotReady()
        this.router.navigate(['/login']); // go back to login page
      },
      error: (err: unknown) => {
        console.error('Logout failed', err);
      }
    });
  }
}


