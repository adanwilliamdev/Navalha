import { CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { mensagemErro } from '../../core/erro';
import { Produto, Servico } from '../../core/models';
import { API } from '../../core/api';

interface FormServico {
  id?: number; nome: string; categoria: string; duracaoMinutos: number | null; preco: number | null; ativo: boolean;
  insumos: { produtoId: number | null; quantidade: number | null }[];
}

@Component({
  selector: 'app-servicos',
  standalone: true,
  imports: [FormsModule, CurrencyPipe],
  template: `
    <div class="linha" style="margin-bottom:1rem">
      <h1 style="margin:0">Serviços</h1>
      <span class="espaco"></span>
      @if (auth.isAdmin()) { <button class="primario" (click)="novo()">+ Novo serviço</button> }
    </div>

    @if (erro()) { <div class="erro">{{ erro() }}</div> }

    @if (form(); as f) {
      <form class="card" style="margin-bottom:1rem" (ngSubmit)="salvar()">
        <h2>{{ f.id ? 'Editar' : 'Novo' }} serviço</h2>
        <div class="form-grid">
          <div class="campo"><label>Nome *</label><input name="nome" [(ngModel)]="f.nome" required></div>
          <div class="campo"><label>Categoria</label><input name="categoria" [(ngModel)]="f.categoria" placeholder="Cabelo, Unhas…"></div>
          <div class="campo"><label>Duração (min) *</label><input type="number" name="dur" min="5" step="5" [(ngModel)]="f.duracaoMinutos" required></div>
          <div class="campo"><label>Preço (R$) *</label><input type="number" name="preco" min="0" step="0.01" [(ngModel)]="f.preco" required></div>
        </div>
        <div class="campo"><label><input type="checkbox" name="ativo" [(ngModel)]="f.ativo"> Ativo</label></div>

        <h2>Insumos consumidos (baixa automática no estoque)</h2>
        @for (i of f.insumos; track $index) {
          <div class="linha" style="margin-bottom:.5rem">
            <select [name]="'prod' + $index" style="flex:2" [(ngModel)]="i.produtoId">
              <option [ngValue]="null">Produto…</option>
              @for (p of produtos(); track p.id) { <option [ngValue]="p.id">{{ p.nome }} ({{ p.unidade }})</option> }
            </select>
            <input type="number" [name]="'qtd' + $index" style="flex:1" min="0" step="0.001" placeholder="Qtd" [(ngModel)]="i.quantidade">
            <button type="button" class="mini perigo" (click)="removerInsumo($index)">Remover</button>
          </div>
        }
        <button type="button" class="mini" (click)="addInsumo()">+ Adicionar insumo</button>

        <div class="linha" style="margin-top:1rem">
          <button class="primario" [disabled]="salvando()">{{ salvando() ? 'Salvando…' : 'Salvar' }}</button>
          <button type="button" (click)="form.set(null); erro.set('')">Cancelar</button>
        </div>
      </form>
    }

    <div class="card tabela-wrap">
      <table>
        <thead><tr><th>Serviço</th><th>Categoria</th><th>Duração</th><th>Preço</th><th>Insumos</th><th></th></tr></thead>
        <tbody>
          @for (s of itens(); track s.id) {
            <tr>
              <td>{{ s.nome }}</td><td>{{ s.categoria }}</td><td>{{ s.duracaoMinutos }} min</td>
              <td>{{ s.preco | currency:'BRL' }}</td><td>{{ s.insumos.length }}</td>
              <td class="linha" style="justify-content:flex-end">
                @if (auth.isAdmin()) {
                  <button class="mini" (click)="editar(s)">Editar</button>
                  <button class="mini perigo" (click)="excluir(s)">Excluir</button>
                }
              </td>
            </tr>
          } @empty { <tr><td colspan="6" class="suave">Nenhum serviço cadastrado.</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class ServicosComponent implements OnInit {
  private http = inject(HttpClient);
  readonly auth = inject(AuthService);

  itens = signal<Servico[]>([]);
  produtos = signal<Produto[]>([]);
  form = signal<FormServico | null>(null);
  erro = signal('');
  salvando = signal(false);

  ngOnInit() {
    this.carregar();
    this.http.get<Produto[]>(`${API}/produtos`).subscribe(l => this.produtos.set(l));
  }

  carregar() {
    this.http.get<Servico[]>(`${API}/servicos`).subscribe({
      next: l => this.itens.set(l),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }

  novo() {
    this.form.set({ nome: '', categoria: '', duracaoMinutos: 60, preco: null, ativo: true, insumos: [] });
  }

  editar(s: Servico) {
    this.form.set({
      id: s.id, nome: s.nome, categoria: s.categoria ?? '', duracaoMinutos: s.duracaoMinutos, preco: s.preco,
      ativo: s.ativo !== false,
      insumos: s.insumos.map(i => ({ produtoId: i.produto.id, quantidade: i.quantidade })),
    });
  }

  addInsumo() { this.form.update(f => f && { ...f, insumos: [...f.insumos, { produtoId: null, quantidade: null }] }); }
  removerInsumo(i: number) { this.form.update(f => f && { ...f, insumos: f.insumos.filter((_, idx) => idx !== i) }); }

  salvar() {
    const f = this.form();
    if (!f) return;
    const corpo = {
      nome: f.nome, categoria: f.categoria, duracaoMinutos: f.duracaoMinutos, preco: f.preco, ativo: f.ativo,
      insumos: f.insumos
        .filter(i => i.produtoId && i.quantidade)
        .map(i => ({ produto: { id: i.produtoId }, quantidade: i.quantidade })),
    };
    this.salvando.set(true);
    this.erro.set('');
    const req = f.id ? this.http.put(`${API}/servicos/${f.id}`, corpo) : this.http.post(`${API}/servicos`, corpo);
    req.subscribe({
      next: () => { this.salvando.set(false); this.form.set(null); this.carregar(); },
      error: e => { this.salvando.set(false); this.erro.set(mensagemErro(e)); },
    });
  }

  excluir(s: Servico) {
    if (!window.confirm(`Excluir o serviço "${s.nome}"?`)) return;
    this.http.delete(`${API}/servicos/${s.id}`).subscribe({
      next: () => this.carregar(),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }
}
