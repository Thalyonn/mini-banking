import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);

  getRegularUsersPaged(page: number, size: number = 10) {
    return this.http.get<any>(`/api/admin/users/regular/paged?page=${page}&size=${size}`, { withCredentials: true });
  }

  getAllAccountsPaged(page: number, size: number = 10) {
    return this.http.get<any>(`/api/admin/accounts/paged?page=${page}&size=${size}`, { withCredentials: true });
  }
}
