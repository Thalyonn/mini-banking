import { Routes } from '@angular/router';
import { LoginComponent } from './login/login';
import { AccountListComponent } from './components/account-list/account-list';
import { Register } from './register/register';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'accounts', component: AccountListComponent },
  { path: 'register', component: Register },
  { path: '', redirectTo: 'register', pathMatch: 'full' },
  { path: '**', redirectTo: 'register' }
];
