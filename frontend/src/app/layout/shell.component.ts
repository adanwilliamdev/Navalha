import { Component, computed, inject, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { IconeComponent, NomeIcone } from '../shared/icone.component';

interface ItemMenu { rota: string; rotulo: string; icone: NomeIcone; acesso?: 'equipe' | 'admin'; }

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconeComponent],
  template: `
    <div class="app">
      <aside class="lateral">
        <a class="marca" routerLink="/dashboard" aria-label="Lumina, ir para o painel">
          <svg viewBox="0 0 40 40" width="38" height="38" aria-hidden="true">
            <defs><linearGradient id="gota-shell" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#f58bb1"/><stop offset="1" stop-color="#8e6fd8"/></linearGradient></defs>
            <path d="M20 3S7 16.5 7 25a13 13 0 0 0 26 0C33 16.5 20 3 20 3Z" fill="url(#gota-shell)"/>
            <path d="M20 13s-5.5 6.2-5.5 10.2a5.5 5.5 0 0 0 11 0C25.5 19.2 20 13 20 13Z" fill="#fff" fill-opacity=".55"/>
          </svg>
          <span>Lumina</span>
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

    /* barra lateral flutuante em ameixa, com brilho rosa e lilás */
    .lateral {
      position: sticky; top: 1.25rem; flex: none; width: 252px; height: calc(100vh - 2.5rem);
      display: flex; flex-direction: column; gap: 1.6rem; padding: 1.5rem 1rem 1rem;
      color: #fff; overflow: hidden; isolation: isolate;
      border-radius: 34px 34px 34px 34px;
      background: linear-gradient(170deg, #3d2049 0%, #2d1b33 55%, #43203f 100%);
      box-shadow: 0 30px 60px -30px rgba(61, 20, 70, .65);
    }
    .lateral::before, .lateral::after { content: ''; position: absolute; z-index: -1; border-radius: 50%; filter: blur(40px); }
    .lateral::before { width: 220px; height: 220px; top: -70px; right: -90px; background: rgba(214, 52, 111, .55); }
    .lateral::after { width: 240px; height: 240px; bottom: -110px; left: -90px; background: rgba(142, 111, 216, .5); }

    .marca { display: flex; align-items: center; gap: .7rem; padding: 0 .5rem; color: #fff; text-decoration: none; }
    .marca span { font-family: var(--fonte-titulo); font-variation-settings: 'SOFT' 100; font-size: 1.65rem; font-weight: 500; letter-spacing: -.02em; }

    nav { display: flex; flex-direction: column; gap: .25rem; flex: 1; overflow-y: auto; scrollbar-width: none; }
    nav a {
      display: flex; align-items: center; gap: .85rem; padding: .72rem 1rem; border-radius: 999px;
      color: #ead9ef; text-decoration: none; font-weight: 500; transition: background .25s, color .25s, transform .25s;
    }
    nav a:hover { background: rgba(255, 255, 255, .09); color: #fff; }
    nav a.ativo {
      color: #fff; font-weight: 600;
      background: linear-gradient(135deg, #e04b85, #b32568);
      box-shadow: 0 12px 24px -12px rgba(224, 75, 133, .9);
    }
    nav a:focus-visible, .sair:focus-visible, .marca:focus-visible { outline-color: #fff; }

    .perfil { display: flex; align-items: center; gap: .7rem; padding: .6rem; border-radius: 26px; background: rgba(255, 255, 255, .08); }
    .avatar {
      flex: none; width: 2.6rem; height: 2.6rem; display: grid; place-items: center;
      border-radius: 20px 6px 20px 6px; background: linear-gradient(135deg, #ffb7cf, #b79cf0); color: #2d1b33;
      font-family: var(--fonte-titulo); font-size: 1.2rem; font-weight: 600;
    }
    .quem { display: flex; flex-direction: column; min-width: 0; flex: 1; line-height: 1.25; }
    .quem strong { font-size: .92rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .quem small { color: #cdb6d6; font-size: .8rem; }
    .sair { flex: none; width: 2.4rem; height: 2.4rem; padding: 0; color: #fff; background: rgba(255, 255, 255, .1); border-color: transparent; }
    .sair:hover { background: rgba(255, 255, 255, .22); border-color: transparent; }

    main { flex: 1; min-width: 0; max-width: 1180px; margin: 0 auto; padding: .75rem .75rem 2.5rem; }

    /* celular e tablet: a barra vira uma pílula fixa na base */
    @media (max-width: 900px) {
      .app { flex-direction: column; padding: .9rem .9rem 6.5rem; }
      .lateral {
        position: fixed; z-index: 30; top: auto; left: .75rem; right: .75rem; bottom: .75rem; width: auto; height: auto;
        flex-direction: row; align-items: center; gap: .25rem; padding: .45rem; border-radius: 999px;
      }
      .marca, .quem { display: none; }
      nav { flex-direction: row; overflow-x: auto; overflow-y: hidden; gap: .15rem; }
      nav a { flex: none; flex-direction: column; gap: .1rem; padding: .45rem .8rem; border-radius: 22px; font-size: .7rem; }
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
    { rota: '/fichas-tecnicas', rotulo: 'Fichas técnicas', icone: 'fichas', acesso: 'equipe' },
    { rota: '/profissionais', rotulo: 'Profissionais', icone: 'profissionais', acesso: 'equipe' },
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
  papel = computed(() => (this.auth.isAdmin() ? 'Administradora' : this.auth.temPerfil('PROFISSIONAL') ? 'Profissional' : 'Cliente'));
}
