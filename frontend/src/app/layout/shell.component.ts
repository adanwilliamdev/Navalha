import { Component, computed, inject, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { IconeComponent, NomeIcone } from '../shared/icone.component';
import { LogoComponent } from '../shared/logo.component';

interface ItemMenu { rota: string; rotulo: string; icone: NomeIcone; acesso?: 'equipe' | 'admin'; }

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconeComponent, LogoComponent],
  template: `
    <div class="app">
      <aside class="lateral">
        <a class="marca" routerLink="/dashboard" aria-label="Seu Barbeiro, ir para o painel">
          <app-logo [tamanho]="38" />
        </a>

        <nav aria-label="Principal">
          @for (item of menu; track item.rota) {
            @if (visivel(item)) {
              <a [routerLink]="item.rota" routerLinkActive="ativo">
                <app-icone [nome]="item.icone" />
                <span>{{ item.rotulo }}</span>
              </a>
            }
          }
        </nav>

        <div class="perfil">
          <span class="avatar">{{ inicial() }}</span>
          <div class="quem">
            <strong>{{ auth.sessao()?.nome }}</strong>
            <small>{{ papel() }}</small>
          </div>
          <button class="sair" type="button" aria-label="Sair" title="Sair" (click)="auth.logout()">
            <app-icone nome="sair" />
          </button>
        </div>
      </aside>

      <main><router-outlet /></main>
    </div>
  `,
  styles: [`
    .app { display: flex; gap: 1.25rem; padding: 1.25rem; min-height: 100vh; }

    /* barra lateral em carvão, com filete de latão */
    .lateral {
      position: sticky; top: 1.25rem; flex: none; width: 252px; height: calc(100vh - 2.5rem);
      display: flex; flex-direction: column; gap: 1.6rem; padding: 1.5rem 1rem 1rem;
      color: var(--creme); overflow: hidden;
      border-radius: 18px;
      background: linear-gradient(180deg, #1a1714 0%, #12100e 100%);
      border: 1px solid rgba(201, 160, 95, .16);
      box-shadow: 0 30px 60px -30px rgba(0, 0, 0, .9);
    }

    .marca { display: flex; align-items: center; padding: 0 .5rem; color: var(--creme); text-decoration: none; }

    nav { display: flex; flex-direction: column; gap: .25rem; flex: 1; overflow-y: auto; scrollbar-width: none; }
    nav a {
      display: flex; align-items: center; gap: .85rem; padding: .72rem 1rem; border-radius: var(--raio-m);
      color: #c9bca6; text-decoration: none; font-weight: 500; transition: background .25s, color .25s;
    }
    nav a:hover { background: rgba(239, 228, 207, .06); color: var(--creme); }
    nav a.ativo {
      color: var(--latao-forte); font-weight: 600;
      background: var(--latao-claro);
      box-shadow: inset 3px 0 0 var(--latao);
    }
    nav a:focus-visible, .sair:focus-visible, .marca:focus-visible { outline-color: var(--latao-forte); }

    .perfil { display: flex; align-items: center; gap: .7rem; padding: .6rem; border-radius: 14px; background: rgba(239, 228, 207, .05); }
    .avatar {
      flex: none; width: 2.6rem; height: 2.6rem; display: grid; place-items: center;
      border-radius: var(--raio-m); background: linear-gradient(180deg, #d8b072, #c09550); color: #1b1408;
      font-family: var(--fonte-titulo); font-size: 1.5rem; font-weight: 700;
    }
    .quem { display: flex; flex-direction: column; min-width: 0; flex: 1; line-height: 1.25; }
    .quem strong { font-size: .92rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .quem small { color: var(--texto-suave); font-size: .8rem; }
    .sair { flex: none; width: 2.4rem; height: 2.4rem; padding: 0; color: var(--creme); background: rgba(239, 228, 207, .08); border-color: transparent; }
    .sair:hover { background: rgba(239, 228, 207, .16); border-color: transparent; }

    main { flex: 1; min-width: 0; max-width: 1180px; margin: 0 auto; padding: .75rem .75rem 2.5rem; }

    /* celular e tablet: a barra vira uma faixa fixa na base */
    @media (max-width: 900px) {
      .app { flex-direction: column; padding: .9rem .9rem 6.5rem; }
      .lateral {
        position: fixed; z-index: 30; top: auto; left: .75rem; right: .75rem; bottom: .75rem; width: auto; height: auto;
        flex-direction: row; align-items: center; gap: .25rem; padding: .45rem; border-radius: 18px;
      }
      .marca, .quem { display: none; }
      nav { flex-direction: row; overflow-x: auto; overflow-y: hidden; gap: .15rem; }
      nav a { flex: none; flex-direction: column; gap: .1rem; padding: .45rem .8rem; border-radius: var(--raio-m); font-size: .7rem; }
      nav a.ativo { box-shadow: inset 0 -3px 0 var(--latao); }
      .perfil { flex: none; padding: 0; background: none; }
      .avatar { display: none; }
      main { padding: .25rem 0 0; }
    }
  `],
})
export class ShellComponent implements OnInit {
  auth = inject(AuthService);

  menu: ItemMenu[] = [
    { rota: '/dashboard', rotulo: 'Painel', icone: 'painel', acesso: 'equipe' },
    { rota: '/agenda', rotulo: 'Agenda', icone: 'agenda', acesso: 'equipe' },
    { rota: '/clientes', rotulo: 'Clientes', icone: 'clientes', acesso: 'equipe' },
    { rota: '/fichas-tecnicas', rotulo: 'Fichas', icone: 'fichas', acesso: 'equipe' },
    { rota: '/profissionais', rotulo: 'Barbeiros', icone: 'profissionais', acesso: 'equipe' },
    { rota: '/servicos', rotulo: 'Serviços', icone: 'servicos', acesso: 'equipe' },
    { rota: '/estoque', rotulo: 'Estoque', icone: 'estoque', acesso: 'equipe' },
    { rota: '/financeiro', rotulo: 'Financeiro', icone: 'financeiro', acesso: 'admin' },
    { rota: '/google-calendar', rotulo: 'Google Agenda', icone: 'sincronizar', acesso: 'equipe' },
    { rota: '/usuarios', rotulo: 'Usuários', icone: 'usuarios', acesso: 'admin' },
    { rota: '/conta', rotulo: 'Minha conta', icone: 'conta' },
  ];

  ngOnInit() {
    // atualiza nome/perfis; se a conta foi desativada o interceptor recebe 401 e desloga
    this.auth.sincronizar().subscribe({ error: () => {} });
  }

  visivel(item: ItemMenu): boolean {
    if (item.acesso === 'admin') return this.auth.isAdmin();
    if (item.acesso === 'equipe') return this.auth.isEquipe();
    return true;
  }


  inicial = computed(() => (this.auth.sessao()?.nome ?? '?').trim().charAt(0).toUpperCase());
  papel = computed(() => (this.auth.isAdmin() ? 'Administrador' : this.auth.temPerfil('PROFISSIONAL') ? 'Barbeiro' : 'Cliente'));
}
