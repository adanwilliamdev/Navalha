import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { mensagemErro } from '../../core/erro';
import { ComissaoResumo, Lancamento, ResumoFinanceiro } from '../../core/models';
import { API } from '../../core/api';

const iso = (d: Date) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

@Component({
  selector: 'app-financeiro',
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  template: `
    <div class="linha" style="margin-bottom:1rem">
      <h1 style="margin:0">Financeiro</h1>
      <span class="espaco"></span>
      <input type="date" style="width:160px" [(ngModel)]="de" (ngModelChange)="carregar()">
      <span>até</span>
      <input type="date" style="width:160px" [(ngModel)]="ate" (ngModelChange)="carregar()">
      <button class="primario" (click)="novo()">+ Lançamento</button>
    </div>

    @if (erro()) { <div class="erro">{{ erro() }}</div> }

    @if (resumo(); as r) {
      <div class="grid cols-3">
        <div class="card"><div class="suave">Receitas</div><div class="valor" style="color:var(--ok)">{{ r.receitas | currency:'BRL' }}</div></div>
        <div class="card"><div class="suave">Despesas</div><div class="valor" style="color:var(--erro)">{{ r.despesas | currency:'BRL' }}</div></div>
        <div class="card"><div class="suave">Saldo</div><div class="valor">{{ r.saldo | currency:'BRL' }}</div></div>
      </div>
    }

    @if (form(); as f) {
      <form class="card" style="margin-top:1rem" (ngSubmit)="salvar()">
        <h2>Novo lançamento</h2>
        <div class="form-grid">
          <div class="campo"><label>Tipo</label>
            <select name="tipo" [(ngModel)]="f.tipo"><option value="RECEITA">Receita</option><option value="DESPESA">Despesa</option></select></div>
          <div class="campo"><label>Categoria</label>
            <select name="cat" [(ngModel)]="f.categoria">
              <option value="OUTROS">Outros</option><option value="SERVICO">Serviço</option>
              <option value="COMPRA_ESTOQUE">Compra de estoque</option><option value="COMISSAO">Comissão</option>
            </select></div>
          <div class="campo"><label>Descrição *</label><input name="desc" [(ngModel)]="f.descricao" required></div>
          <div class="campo"><label>Valor (R$) *</label><input type="number" name="valor" min="0.01" step="0.01" [(ngModel)]="f.valor" required></div>
          <div class="campo"><label>Data *</label><input type="date" name="data" [(ngModel)]="f.data" required></div>
        </div>
        <div class="linha">
          <button class="primario">Salvar</button>
          <button type="button" (click)="form.set(null); erro.set('')">Cancelar</button>
        </div>
      </form>
    }

    <div class="grid cols-2" style="margin-top:1rem">
      <div class="card tabela-wrap">
        <h2>Comissões no período</h2>
        <table>
          <thead><tr><th>Profissional</th><th>Total</th></tr></thead>
          <tbody>
            @for (c of comissoes(); track c.profissionalId) {
              <tr><td>{{ c.profissional }}</td><td>{{ c.total | currency:'BRL' }}</td></tr>
            } @empty { <tr><td colspan="2" class="suave">Sem comissões.</td></tr> }
          </tbody>
        </table>
      </div>
    </div>

    <div class="card tabela-wrap" style="margin-top:1rem">
      <h2>Lançamentos</h2>
      <table>
        <thead><tr><th>Data</th><th>Tipo</th><th>Categoria</th><th>Descrição</th><th>Valor</th><th></th></tr></thead>
        <tbody>
          @for (l of lancamentos(); track l.id) {
            <tr>
              <td>{{ l.data | date:'dd/MM/yyyy' }}</td>
              <td><span class="badge" [class]="'badge ' + l.tipo">{{ l.tipo }}</span></td>
              <td>{{ l.categoria }}</td><td>{{ l.descricao }}</td>
              <td>{{ l.valor | currency:'BRL' }}</td>
              <td><button class="mini perigo" (click)="excluir(l)">Excluir</button></td>
            </tr>
          } @empty { <tr><td colspan="6" class="suave">Nenhum lançamento no período.</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class FinanceiroComponent implements OnInit {
  private http = inject(HttpClient);

  de = iso(new Date(new Date().getFullYear(), new Date().getMonth(), 1));
  ate = iso(new Date(new Date().getFullYear(), new Date().getMonth() + 1, 0));
  resumo = signal<ResumoFinanceiro | null>(null);
  comissoes = signal<ComissaoResumo[]>([]);
  lancamentos = signal<Lancamento[]>([]);
  form = signal<{ tipo: string; categoria: string; descricao: string; valor: number | null; data: string } | null>(null);
  erro = signal('');

  ngOnInit() { this.carregar(); }

  private params() { return new HttpParams().set('de', this.de).set('ate', this.ate); }

  carregar() {
    const params = this.params();
    const falha = (e: unknown) => this.erro.set(mensagemErro(e));
    this.http.get<ResumoFinanceiro>(`${API}/financeiro/resumo`, { params }).subscribe({ next: r => this.resumo.set(r), error: falha });
    this.http.get<ComissaoResumo[]>(`${API}/financeiro/comissoes`, { params }).subscribe({ next: r => this.comissoes.set(r), error: falha });
    this.http.get<Lancamento[]>(`${API}/financeiro/lancamentos`, { params }).subscribe({ next: r => this.lancamentos.set(r), error: falha });
  }

  novo() { this.form.set({ tipo: 'DESPESA', categoria: 'OUTROS', descricao: '', valor: null, data: iso(new Date()) }); }

  salvar() {
    const f = this.form();
    if (!f) return;
    this.erro.set('');
    this.http.post(`${API}/financeiro/lancamentos`, f).subscribe({
      next: () => { this.form.set(null); this.carregar(); },
      error: e => this.erro.set(mensagemErro(e)),
    });
  }

  excluir(l: Lancamento) {
    if (!window.confirm('Excluir este lançamento?')) return;
    this.http.delete(`${API}/financeiro/lancamentos/${l.id}`).subscribe({
      next: () => this.carregar(),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }
}
