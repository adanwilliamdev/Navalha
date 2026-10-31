import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { Dashboard, Produto } from '../../core/models';
import { mensagemErro } from '../../core/erro';
import { API } from '../../core/api';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, RouterLink],
  template: `
    <header class="topo">
      <div>
        <h1>{{ saudacao }}, {{ primeiroNome }}</h1>
        <p class="sub">{{ resumoDoDia() }}</p>
      </div>
      <div class="acoes"><a class="atalho" routerLink="/agenda">Abrir agenda</a></div>
    </header>

    @if (erro()) { <div class="erro" role="alert">{{ erro() }}</div> }

    @if (d(); as d) {
      <section class="card numeros" aria-label="Resumo">
        <div class="numero">
          <strong>{{ d.agendamentosHoje }}</strong>
          <span>{{ d.agendamentosHoje === 1 ? 'atendimento hoje' : 'atendimentos hoje' }}</span>
        </div>
        <div class="numero">
          <strong>{{ d.clientesAtivos }}</strong>
          <span>{{ d.clientesAtivos === 1 ? 'cliente ativo' : 'clientes ativos' }}</span>
        </div>
        @if (d.receitaMes !== null) {
          <div class="numero">
            <strong>{{ d.receitaMes | currency:'BRL' }}</strong>
            <span>recebidos neste mês</span>
          </div>
        }
      </section>

      <div class="grid cols-2">
        <section class="card">
          <h2>Próximos atendimentos</h2>
          <ol class="fio">
            @for (a of d.proximos; track a.id) {
              <li>
                <time>{{ a.dataHoraInicio | date:'EEE dd/MM, HH:mm' }}</time>
                <strong>{{ a.cliente.nome }}</strong>
                <span class="suave">{{ a.servico.nome }} com {{ a.profissional.nome }}</span>
              </li>
            } @empty {
              <li class="vazio">Nada marcado por enquanto. <a routerLink="/agenda">Agendar um atendimento</a></li>
            }
          </ol>
        </section>

        <section class="card">
          <h2>Estoque pedindo reposição</h2>
          <ul class="niveis">
            @for (p of d.estoqueBaixo; track p.id) {
              <li>
                <div class="linha">
                  <strong>{{ p.nome }}</strong>
                  <span class="espaco"></span>
                  <span class="badge baixo">{{ p.quantidadeEstoque }} {{ p.unidade }}</span>
                </div>
                <div class="barra" role="img" [attr.aria-label]="'Nível em ' + nivel(p) + '% do mínimo'">
                  <i [style.width.%]="nivel(p)"></i>
                </div>
              </li>
            } @empty {
              <li class="vazio">Tudo em dia. Nenhum produto abaixo do mínimo.</li>
            }
          </ul>
        </section>
      </div>
    }
  `,
  styles: [`
    .atalho {
      display: inline-flex; padding: .65rem 1.3rem; border-radius: var(--raio-m); font-weight: 600; text-decoration: none;
      color: #1b1408; background: linear-gradient(180deg, #d8b072, #c09550); box-shadow: 0 10px 24px -14px rgba(201, 160, 95, .7);
      transition: transform .2s, filter .2s;
    }
    .atalho:hover { transform: translateY(-1px); filter: brightness(1.07); }

    /* resumo em um painel só, separado por fios, em vez de três cartões iguais */
    .numeros { display: flex; flex-wrap: wrap; padding: 0; margin-bottom: 1.25rem; overflow: hidden; border-radius: var(--raio-g); }
    .numero { flex: 1 1 200px; padding: 1.5rem 1.75rem; display: flex; flex-direction: column; gap: .15rem; }
    .numero + .numero { border-left: 1.5px dashed rgba(201, 160, 95, .22); }
    .numero strong { font-family: var(--fonte-titulo); font-size: clamp(2.5rem, 4vw, 3.3rem); font-weight: 600; line-height: 1; color: var(--latao-forte); }
    .numero span { color: var(--texto-suave); }

    /* linha do tempo: a ordem cronológica é a informação */
    .fio { list-style: none; margin: 0; padding: 0 0 0 1.6rem; position: relative; display: flex; flex-direction: column; gap: 1.1rem; }
    .fio::before { content: ''; position: absolute; left: .4rem; top: .5rem; bottom: .5rem; width: 2px; border-radius: 2px; background: rgba(201, 160, 95, .3); }
    .fio li { position: relative; display: flex; flex-direction: column; }
    .fio li:not(.vazio)::before { content: ''; position: absolute; left: -1.62rem; top: .4rem; width: .8rem; height: .8rem; border-radius: 50%; background: var(--latao); box-shadow: 0 0 0 4px var(--latao-claro); }
    .fio time { font-size: .85rem; font-weight: 600; color: var(--latao-forte); }
    .fio li.vazio { padding: .5rem 0; text-align: left; }
    .fio li.vazio::before { display: none; }

    .niveis { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 1.1rem; }
    .barra { height: .55rem; margin-top: .5rem; border-radius: 999px; background: var(--aviso-claro); overflow: hidden; }
    .barra i { display: block; height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--bordo), var(--aviso)); }
    .niveis .vazio { text-align: left; padding: .5rem 0; }
  `],
})
export class DashboardComponent {
  private auth = inject(AuthService);
  d = signal<Dashboard | null>(null);
  erro = signal('');

  readonly primeiroNome = (this.auth.sessao()?.nome ?? '').trim().split(/\s+/)[0] || 'bem-vindo';
  readonly saudacao = (() => {
    const h = new Date().getHours();
    return h < 12 ? 'Bom dia' : h < 18 ? 'Boa tarde' : 'Boa noite';
  })();

  constructor() {
    inject(HttpClient).get<Dashboard>(`${API}/dashboard`).subscribe({
      next: r => this.d.set(r),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }

  resumoDoDia(): string {
    const n = this.d()?.agendamentosHoje;
    if (n === undefined) return 'Preparando o seu dia…';
    if (n === 0) return 'Nenhum atendimento marcado para hoje.';
    return n === 1 ? 'Você tem 1 atendimento marcado para hoje.' : `Você tem ${n} atendimentos marcados para hoje.`;
  }

  /** Quanto resta do estoque mínimo, em %, limitado a 0-100. */
  nivel(p: Produto): number {
    if (!p.estoqueMinimo) return 0;
    return Math.max(4, Math.min(100, Math.round((p.quantidadeEstoque / p.estoqueMinimo) * 100)));
  }
}
