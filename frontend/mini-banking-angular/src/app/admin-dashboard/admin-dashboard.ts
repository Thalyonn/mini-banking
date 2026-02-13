import { Component, signal, inject, afterNextRender } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminService } from '../services/admin';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.css']
})
export class AdminDashboardComponent {
  private adminService = inject(AdminService);
  
  //state signals
  view = signal<'users' | 'accounts'>('users');
  users = signal<any[]>([]);
  accounts = signal<any[]>([]);
  loading = signal<boolean>(false);

  constructor() {
    afterNextRender(() => {
      this.loadAllData();
    });
  }

  loadAllData() {
    this.loading.set(true);
    
    //fetch users
    this.adminService.getRegularUsers().subscribe({
      next: (data) => this.users.set(data),
      error: (err) => console.error('Failed to load users', err)
    });

    //fetch accounts
    this.adminService.getAllAccounts().subscribe({
      next: (data) => {
        this.accounts.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Failed to load accounts', err);
        this.loading.set(false);
      }
    });
  }

  switchView(newView: 'users' | 'accounts') {
    this.view.set(newView);
  }
}
