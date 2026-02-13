import { Routes } from '@angular/router';
import { LoginComponent } from './login/login';
import { AccountListComponent } from './components/account-list/account-list';
import { Register } from './register/register';
import { LandingPage } from './landing-page/landing-page';
import { AuthGuard } from './services/authguard';

export const routes: Routes = [
  { path: 'signin', component: LoginComponent },
  { path: 'accounts', component: AccountListComponent, canActivate: [AuthGuard] },
  { path: 'register', component: Register },
  { path: '', component: LandingPage, pathMatch: 'full' },
  { path: '**', redirectTo: '' }
];
