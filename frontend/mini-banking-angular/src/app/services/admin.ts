import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);

  getAllAccounts() {
    return this.http.get<any[]>('/api/admin/accounts', { withCredentials: true });
  }

  getRegularUsers() {
    return this.http.get<any[]>('/api/admin/users/regular', { withCredentials: true });
  }
}
