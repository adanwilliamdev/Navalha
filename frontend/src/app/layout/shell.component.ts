import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="layout">
      <aside>
        <div class="marca">✦ Lumina</div>
        <nav>
          @for (item of menu; track item.rota) {
            @if (!item.admin || auth.isAdmin()) {
              <a [routerLink]="item.rota" routerLinkActive="ativo">{{ item.rotulo }}</a>
            }
          }
        </nav>
        <div class="usuario">
          <div>{{ auth.sessao()?.nome }}</div>
          <button class="mini" (click)="auth.logout()">Sair</button>
        </div>
      </aside>
      <main><router-outlet /></main>
    </div>
  `,
  styles: [`
    .layout { display: flex; min-height: 100vh; }
    aside { width: 220px; background: #3b0764; color: #fff; display: flex; flex-direction: column; padding: 1rem; position: sticky; top: 0; height: 100vh; }
    .marca { font-size: 1.3rem; font-weight: 700; margin-bottom: 1.5rem; }
    nav { display: flex; flex-direction: column; gap: .2rem; flex: 1; }
    nav a { color: #e9d5ff; text-decoration: none; padding: .55rem .75rem; border-radius: 8px; }
    nav a:hover { background: rgba(255,255,255,.08); }
    nav a.ativo { background: var(--roxo); color: #fff; font-weight: 600; }
    .usuario { font-size: .85rem; display: flex; flex-direction: column; gap: .5rem; }
    main { flex: 1; padding: 1.75rem; max-width: 1200px; min-width: 0; }
    @media (max-width: 760px) {
      .layout { flex-direction: column; }
      aside { width: 100%; height: auto; position: static; }
      nav { flex-direction: row; flex-wrap: wrap; }
    }
  `],
})
export class ShellComponent {
  auth = inject(AuthService);
  menu = [
    { rota: '/dashboard', rotulo: 'Dashboard' },
    { rota: '/agenda', rotulo: 'Agenda' },
    { rota: '/clientes', rotulo: 'Clientes' },
    { rota: '/fichas-tecnicas', rotulo: 'Fichas técnicas' },
    { rota: '/profissionais', rotulo: 'Profissionais' },
    { rota: '/servicos', rotulo: 'Serviços' },
    { rota: '/estoque', rotulo: 'Estoque' },
    { rota: '/financeiro', rotulo: 'Financeiro', admin: true },
  ];
}
