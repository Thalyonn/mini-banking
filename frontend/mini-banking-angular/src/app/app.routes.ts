import { Routes } from '@angular/router';
import { LoginComponent } from './login/login';
import { AccountListComponent } from './components/account-list/account-list';
import { TransactionComponent } from './components/transaction-history/transaction-history';

import { Register } from './register/register';
import { LandingPage } from './landing-page/landing-page';
export const routes: Routes = [
  { path: 'signin', component: LoginComponent },
  { path: 'accounts', component: AccountListComponent },
  { path: 'register', component: Register },
  { path: 'transaction-history', component: TransactionComponent },
  { path: '', component: LandingPage, pathMatch: 'full' },
  { path: '**', redirectTo: '' }
];
