import { Component, signal, inject, afterNextRender } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminService } from '../services/admin';
import { Router } from '@angular/router';
@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.css']
})
export class AdminDashboardComponent {
  private adminService = inject(AdminService);

  view = signal<'users' | 'accounts'>('users');
  loading = signal<boolean>(false);

  // Pagination Signals (Spring uses 0-based indexing)
  userPage = signal<number>(0);
  userTotalPages = signal<number>(0);

  accountPage = signal<number>(0);
  accountTotalPages = signal<number>(0);

  users = signal<any[]>([]);
  accounts = signal<any[]>([]);

  constructor(private router: Router) {
    afterNextRender(() => {
      this.loadUsers(0);
      this.loadAccounts(0);
    });
  }
//Probably will be temporary
goToTransactionHistory(): void {
  this.router.navigate(['/admin/transaction-history']);
}
  loadUsers(page: number) {
    this.loading.set(true);
    this.adminService.getRegularUsersPaged(page).subscribe({
      next: (res) => {
        this.users.set(res.content); // Spring Page data is in 'content'
        this.userTotalPages.set(res.totalPages);
        this.userPage.set(res.number);
        this.loading.set(false);
      }
    });
  }

  loadAccounts(page: number) {
    this.loading.set(true);
    this.adminService.getAllAccountsPaged(page).subscribe({
      next: (res) => {
        this.accounts.set(res.content);
        this.accountTotalPages.set(res.totalPages);
        this.accountPage.set(res.number);
        this.loading.set(false);
      }
    });
  }

  changePage(delta: number) {
    if (this.view() === 'users') {
      const target = this.userPage() + delta;
      if (target >= 0 && target < this.userTotalPages()) this.loadUsers(target);
    } else {
      const target = this.accountPage() + delta;
      if (target >= 0 && target < this.accountTotalPages()) this.loadAccounts(target);
    }
  }
}
