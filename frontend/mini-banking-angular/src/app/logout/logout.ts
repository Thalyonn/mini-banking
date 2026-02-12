import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './services/auth'

@Component({
  selector: 'app-logout',
  styleUrl: './logout.css',
})
export class Logout {
  onLogout() {
    this.authService.logout().subscribe({
      next: () => {
        this.router.navigate(['/login'])
      },
      error: err => {
        console.error('Logout failed', err);
      }
    })
  }
}
