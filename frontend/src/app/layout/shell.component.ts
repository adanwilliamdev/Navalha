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
    .app { display: flex; min-height: 100vh; }

    /* barra lateral em marinho de letreiro, encostada na borda */
    .lateral {
      position: sticky; top: 0; flex: none; width: 250px; height: 100vh;
      display: flex; flex-direction: column; gap: 1.75rem; padding: 1.6rem 0 1rem;
      color: var(--papel); overflow: hidden; background: var(--marinho);
    }
    .marca { display: flex; align-items: center; padding: 0 1.4rem; color: #fff; text-decoration: none; }

    nav { display: flex; flex-direction: column; gap: 2px; flex: 1; overflow-y: auto; scrollbar-width: none; }
    nav a {
      position: relative; display: flex; align-items: center; gap: .85rem; padding: .7rem 1.4rem .7rem 1.6rem;
      color: var(--niquel); text-decoration: none; font-weight: 550; transition: background .15s, color .15s;
    }
    nav a:hover { background: var(--marinho-2); color: #fff; }
    nav a.ativo { color: #fff; font-weight: 700; background: var(--marinho-2); }
    /* o poste marca onde você está */
    nav a.ativo::before {
      content: ''; position: absolute; left: 0; top: 0; bottom: 0; width: .55rem;
      background: var(--poste); background-size: 67.88px 67.88px;
    }
    nav a:focus-visible, .sair:focus-visible, .marca:focus-visible { outline-color: #fff; outline-offset: -3px; }

    .perfil { display: flex; align-items: center; gap: .7rem; margin: 0 .8rem; padding: .7rem .6rem; border-top: 1px solid var(--marinho-3); }
    .avatar {
      flex: none; width: 2.5rem; height: 2.5rem; display: grid; place-items: center;
      border-radius: var(--raio-m); background: var(--papel); color: var(--marinho);
      font-size: 1.2rem; font-weight: 800; font-stretch: 125%;
    }
    .quem { display: flex; flex-direction: column; min-width: 0; flex: 1; line-height: 1.25; }
    .quem strong { font-size: .92rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .quem small { color: var(--niquel); font-size: .8rem; }
    .sair { flex: none; width: 2.4rem; height: 2.4rem; padding: 0; color: var(--papel); background: transparent; border-color: var(--marinho-3); }
    .sair:hover { background: var(--vermelho); border-color: var(--vermelho); color: #fff; }

    main { flex: 1; min-width: 0; max-width: 1180px; margin: 0 auto; padding: 2.25rem 2rem 3rem; }

    /* celular e tablet: a barra vira uma faixa fixa na base */
    @media (max-width: 900px) {
      .app { flex-direction: column; padding-bottom: 5.5rem; }
      .lateral {
        position: fixed; z-index: 30; top: auto; left: 0; right: 0; bottom: 0; width: auto; height: auto;
        flex-direction: row; align-items: center; gap: .25rem; padding: .35rem .5rem;
        border-top: 3px solid var(--vermelho);
      }
      .marca, .quem { display: none; }
      nav { flex-direction: row; overflow-x: auto; overflow-y: hidden; gap: .15rem; }
      nav a { flex: none; flex-direction: column; gap: .1rem; padding: .45rem .8rem; border-radius: var(--raio-m); font-size: .7rem; }
      nav a.ativo::before { top: auto; bottom: 0; left: .5rem; right: .5rem; width: auto; height: .3rem; }
      .perfil { flex: none; padding: 0; margin: 0; border: 0; }
      .avatar { display: none; }
      main { padding: 1.4rem 1rem 1rem; }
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
