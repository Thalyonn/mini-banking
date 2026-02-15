import { LoginComponent } from './login/login';
import { AccountListComponent } from './components/account-list/account-list';
import { TransactionComponent } from './components/transaction-history/transaction-history';
import { TransactionAdminComponent } from './components/transaction-history/admin/admin-transaction-history';

import { Register } from './register/register';
import { LandingPage } from './landing-page/landing-page';
import { AdminDashboardComponent } from './admin-dashboard/admin-dashboard';
import { Routes, Router, CanActivateFn, ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './services/auth';
import { Message } from './services/message';
import { toObservable } from '@angular/core/rxjs-interop';
import { filter, map, take, of } from 'rxjs';

const authResolver: ResolveFn<any> = () => {
  return inject(AuthService).checkAuthStatus();
};

const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  //if we already have the role, check it immediately
  if (auth.userRole() !== null && auth.userRole() !== 'GUEST') {
    return auth.userRole() === 'ROLE_ADMIN' ? true : router.parseUrl('/accounts');
  }

  // if it was null (on refresh), wait for the signal to be populated by the resolver
  return toObservable(auth.userRole).pipe(
    filter(role => role !== null && role !== 'GUEST'), //only proceed when signal is not null or unauth'd (GUEST)
    take(1),                       //complete after the first real value
    map(role => {
      console.log(`[Guard] Resolved Role: ${role}`);
      return role === 'ROLE_ADMIN' ? true : router.parseUrl('/accounts');
    })
  );
};

const userGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const message = inject(Message);

  if (auth.userRole() !== null && auth.userRole() !== 'GUEST') {
    return auth.userRole() === 'ROLE_USER' ? true : router.parseUrl('/admin');
  }
  else {
    message.set('Session Expired. Please log in again.');
    return router.parseUrl('/signin');
  }

  return toObservable(auth.userRole).pipe(
    filter(role => role !== null),
    take(1),
    map(role => {
      if (role === 'ROLE_USER') return true;
      if (role === 'ROLE_ADMIN') return router.parseUrl('/admin');
      return router.parseUrl('/signin');
    })
  );
};

export const routes: Routes = [
  { path: 'signin', component: LoginComponent },
  { path: 'register', component: Register },
  { path: '', component: LandingPage, pathMatch: 'full' },
  {
    path: '',
    resolve: { initialAuth: authResolver },
    children: [
      { path: 'accounts', component: AccountListComponent, canActivate: [userGuard] },
      { path: 'admin', component: AdminDashboardComponent, canActivate: [adminGuard] },
      { path: 'admin/transactions', component: TransactionAdminComponent,canActivate: [adminGuard] },
      { path: 'transactions', component: TransactionComponent, canActivate: [userGuard] },


    ]
  },
  { path: '**', redirectTo: '' }
];
