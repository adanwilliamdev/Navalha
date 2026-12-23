import { Routes } from '@angular/router';
import { adminGuard, authGuard, equipeGuard } from './core/auth.guard';
import { CLIENTES, FICHAS, PROFISSIONAIS, PRODUTOS } from './shared/crud-configs';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent) },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell.component').then(m => m.ShellComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      // qualquer usuário autenticado
      { path: 'conta', loadComponent: () => import('./pages/conta/conta.component').then(m => m.ContaComponent) },
      // telas internas (ADMINISTRADOR ou PROFISSIONAL)
      {
        path: '',
        canActivate: [equipeGuard],
        children: [
          { path: 'dashboard', loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent) },
          { path: 'agenda', loadComponent: () => import('./pages/agenda/agenda.component').then(m => m.AgendaComponent) },
          { path: 'clientes', data: { config: CLIENTES }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
          { path: 'fichas-tecnicas', data: { config: FICHAS }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
          { path: 'profissionais', data: { config: PROFISSIONAIS }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
          { path: 'horarios', loadComponent: () => import('./pages/horarios/horarios.component').then(m => m.HorariosComponent) },
          { path: 'servicos', loadComponent: () => import('./pages/servicos/servicos.component').then(m => m.ServicosComponent) },
          { path: 'estoque', data: { config: PRODUTOS }, loadComponent: () => import('./shared/crud-page.component').then(m => m.CrudPageComponent) },
          { path: 'google-calendar', loadComponent: () => import('./pages/google/google-calendar.component').then(m => m.GoogleCalendarComponent) },
          { path: 'financeiro', canActivate: [adminGuard], loadComponent: () => import('./pages/financeiro/financeiro.component').then(m => m.FinanceiroComponent) },
          { path: 'usuarios', canActivate: [adminGuard], loadComponent: () => import('./pages/usuarios/usuarios.component').then(m => m.UsuariosComponent) },
        ],
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
