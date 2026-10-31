import { Routes } from '@angular/router';
import { adminGuard, authGuard } from './core/auth.guard';
import { CLIENTES, FICHAS, PROFISSIONAIS, PRODUTOS } from './shared/crud-configs';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent) },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell.component').then(m => m.ShellComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent) },
      { path: 'agenda', loadComponent: () => import('./pages/agenda/agenda.component').then(m => m.AgendaComponent) },
      { path: 'clientes', data: { config: CLIENTES }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
      { path: 'fichas-tecnicas', data: { config: FICHAS }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
      { path: 'profissionais', data: { config: PROFISSIONAIS }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
      { path: 'servicos', loadComponent: () => import('./pages/servicos/servicos.component').then(m => m.ServicosComponent) },
      { path: 'estoque', data: { config: PRODUTOS }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
      { path: 'financeiro', canActivate: [adminGuard], loadComponent: () => import('./pages/financeiro/financeiro.component').then(m => m.FinanceiroComponent) },
    ],
  },
  { path: '**', redirectTo: '' },
];
