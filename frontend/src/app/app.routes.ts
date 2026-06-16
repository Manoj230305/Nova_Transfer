import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { LayoutComponent } from './components/layout/layout.component';
import { AccountListComponent } from './components/account-list/account-list.component';
import { AccountDetailComponent } from './components/account-detail/account-detail.component';
import { TransferFormComponent } from './components/transfer-form/transfer-form.component';
import { RewardsComponent } from './components/rewards/rewards.component';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'accounts', component: AccountListComponent },
      { path: 'accounts/:id', component: AccountDetailComponent },
      { path: 'transfer', component: TransferFormComponent },
      { path: 'rewards', component: RewardsComponent },
      { path: '', redirectTo: 'accounts', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'accounts' }
];
