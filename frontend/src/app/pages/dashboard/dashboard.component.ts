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
      <section class="placar" aria-label="Resumo">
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
          <ol class="fila">
            @for (a of d.proximos; track a.id) {
              <li>
                <time [attr.datetime]="a.dataHoraInicio">
                  <strong>{{ a.dataHoraInicio | date:'HH:mm' }}</strong>
                  <small>{{ a.dataHoraInicio | date:'EEE dd/MM' }}</small>
                </time>
                <div>
                  <strong>{{ a.cliente.nome }}</strong>
                  <span class="suave">{{ a.servico.nome }} com {{ a.profissional.nome }}</span>
                </div>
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
      display: inline-flex; padding: .62rem 1.3rem; border-radius: var(--raio-m); font-weight: 650; text-decoration: none;
      color: #fff; background: var(--vermelho); border: 1.5px solid var(--vermelho); transition: background .15s;
    }
    .atalho:hover { background: var(--vermelho-forte); border-color: var(--vermelho-forte); }

    /* o placar: números grandes num painel de letreiro, como o quadro de preços da parede */
    .placar { display: flex; flex-wrap: wrap; margin-bottom: 1.25rem; background: var(--marinho); color: var(--papel); border-radius: var(--raio-g); }
    .numero { flex: 1 1 150px; padding: 1.5rem 1.75rem 1.6rem; display: flex; flex-direction: column; gap: .3rem; }
    .numero:last-child:not(:first-child) { flex: 2 1 280px; }
    .numero + .numero { border-left: 1px solid var(--marinho-3); }
    .numero strong { font-size: clamp(2rem, 3.4vw, 2.9rem); white-space: nowrap; font-weight: 800; font-stretch: 125%; line-height: 1; letter-spacing: -.02em; color: #fff; font-variant-numeric: tabular-nums; }
    .numero span { color: var(--niquel); }
    @media (max-width: 640px) { .numero + .numero { border-left: 0; border-top: 1px solid var(--marinho-3); } }

    /* fila do dia: a hora é a informação principal, então ela vem primeiro */
    .fila { list-style: none; margin: 0; padding: 0; }
    .fila li { display: grid; grid-template-columns: 5.2rem 1fr; gap: 1rem; align-items: baseline; padding: .8rem 0; border-top: 1px solid var(--linha); }
    .fila li:first-child { border-top: 0; padding-top: 0; }
    .fila time { display: flex; flex-direction: column; line-height: 1.15; }
    .fila time strong { font-size: 1.45rem; font-weight: 800; font-stretch: 118%; font-variant-numeric: tabular-nums; }
    .fila time small { color: var(--suave-txt); font-size: .8rem; }
    .fila div { display: flex; flex-direction: column; }
    .fila li.vazio { display: block; text-align: left; padding: .5rem 0; border: 0; }

    .niveis { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 1.2rem; }
    .barra { height: .6rem; margin-top: .5rem; border-radius: 1px; background: var(--ladrilho-3); overflow: hidden; }
    .barra i { display: block; height: 100%; background: var(--vermelho); }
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
