import { Routes } from '@angular/router';
import { LoginComponent } from './login/login';
import { AccountListComponent } from './components/account-list/account-list';
import { Register } from './register/register';
import { LandingPage } from './landing-page/landing-page'
import { AdminDashboardComponent } from './admin-dashboard/admin-dashboard';

export const routes: Routes = [
  { path: 'signin', component: LoginComponent },
  { path: 'accounts', component: AccountListComponent },
  { path: 'register', component: Register },
  { path: 'admin', component: AdminDashboardComponent },
  { path: '', component: LandingPage, pathMatch: 'full' },
  { path: '**', redirectTo: '' }
];
