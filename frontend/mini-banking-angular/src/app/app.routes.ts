import { Routes } from '@angular/router';
import { LoginComponent } from './login/login'
import { AccountListComponent } from './components/account-list/account-list'

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'accounts', component: AccountListComponent },
  { path: '', redirectTo: 'accounts', pathMatch: 'full' },
  { path: '**', redirectTo: 'login' }
];
