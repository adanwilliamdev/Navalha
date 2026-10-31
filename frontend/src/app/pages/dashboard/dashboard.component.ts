import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { Dashboard } from '../../core/models';
import { mensagemErro } from '../../core/erro';
import { API } from '../../core/api';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, RouterLink],
  template: `
    <h1>Dashboard</h1>
    @if (erro()) { <div class="erro">{{ erro() }}</div> }
    @if (d(); as d) {
      <div class="grid cols-3">
        <div class="card"><div class="suave">Atendimentos hoje</div><div class="valor">{{ d.agendamentosHoje }}</div></div>
        <div class="card"><div class="suave">Clientes ativos</div><div class="valor">{{ d.clientesAtivos }}</div></div>
        @if (d.receitaMes !== null) {
          <div class="card"><div class="suave">Receita do mês</div><div class="valor">{{ d.receitaMes | currency:'BRL' }}</div></div>
        }
      </div>
      <div class="grid cols-2" style="margin-top:1rem">
        <div class="card">
          <h2>Próximos atendimentos</h2>
          @for (a of d.proximos; track a.id) {
            <div class="linha" style="padding:.4rem 0;border-bottom:1px solid var(--borda)">
              <strong>{{ a.dataHoraInicio | date:'dd/MM HH:mm' }}</strong>
              <span>{{ a.cliente.nome }} · {{ a.servico.nome }}</span>
              <span class="espaco"></span>
              <span class="suave">{{ a.profissional.nome }}</span>
            </div>
          } @empty { <p class="suave">Nada agendado. <a routerLink="/agenda">Abrir agenda</a></p> }
        </div>
        <div class="card">
          <h2>Estoque baixo</h2>
          @for (p of d.estoqueBaixo; track p.id) {
            <div class="linha" style="padding:.4rem 0;border-bottom:1px solid var(--borda)">
              <span>{{ p.nome }}</span><span class="espaco"></span>
              <span class="badge baixo">{{ p.quantidadeEstoque }} {{ p.unidade }}</span>
            </div>
          } @empty { <p class="suave">Tudo em dia.</p> }
        </div>
      </div>
    }
  `,
})
export class DashboardComponent {
  d = signal<Dashboard | null>(null);
  erro = signal('');

  constructor() {
    inject(HttpClient).get<Dashboard>(`${API}/dashboard`).subscribe({
      next: r => this.d.set(r),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }
}
