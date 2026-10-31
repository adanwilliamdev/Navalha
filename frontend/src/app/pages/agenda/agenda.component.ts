import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { mensagemErro } from '../../core/erro';
import { Agendamento, AgendamentoRequest, Cliente, Profissional, Servico, StatusAgendamento } from '../../core/models';
import { API } from '../../core/api';

function hoje(): string {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

@Component({
  selector: 'app-agenda',
  standalone: true,
  imports: [FormsModule, DatePipe],
  template: `
    <div class="linha" style="margin-bottom:1rem">
      <h1 style="margin:0">Agenda</h1>
      <span class="espaco"></span>
      <button (click)="mudarDia(-1)">‹</button>
      <input type="date" style="width:160px" [(ngModel)]="data" (ngModelChange)="carregar()">
      <button (click)="mudarDia(1)">›</button>
      <select style="width:180px" [(ngModel)]="filtroProfissional" (ngModelChange)="carregar()">
        <option [ngValue]="null">Todas as profissionais</option>
        @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
      </select>
      <button class="primario" (click)="novo()">+ Agendar</button>
    </div>

    @if (erro()) { <div class="erro">{{ erro() }}</div> }

    @if (form(); as f) {
      <form class="card" style="margin-bottom:1rem" (ngSubmit)="salvar()">
        <h2>Novo agendamento</h2>
        <div class="form-grid">
          <div class="campo"><label>Cliente *</label>
            <select name="cliente" [(ngModel)]="f.clienteId" required>
              <option [ngValue]="null">Selecione…</option>
              @for (c of clientes(); track c.id) { <option [ngValue]="c.id">{{ c.nome }}</option> }
            </select></div>
          <div class="campo"><label>Profissional *</label>
            <select name="profissional" [(ngModel)]="f.profissionalId" required>
              <option [ngValue]="null">Selecione…</option>
              @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
            </select></div>
          <div class="campo"><label>Serviço *</label>
            <select name="servico" [(ngModel)]="f.servicoId" required>
              <option [ngValue]="null">Selecione…</option>
              @for (s of servicos(); track s.id) { <option [ngValue]="s.id">{{ s.nome }} ({{ s.duracaoMinutos }} min)</option> }
            </select></div>
          <div class="campo"><label>Data e hora *</label>
            <input type="datetime-local" name="inicio" [(ngModel)]="f.inicio" required></div>
        </div>
        <div class="campo">
          <label><input type="checkbox" name="encaixe" [(ngModel)]="f.encaixe"> Encaixe (permite atendimento simultâneo com outro da mesma profissional)</label>
        </div>
        <div class="linha">
          <button class="primario" [disabled]="salvando()">{{ salvando() ? 'Salvando…' : 'Agendar' }}</button>
          <button type="button" (click)="form.set(null); erro.set('')">Cancelar</button>
        </div>
      </form>
    }

    <div class="card tabela-wrap">
      <table>
        <thead><tr><th>Horário</th><th>Cliente</th><th>Serviço</th><th>Profissional</th><th>Status</th><th></th></tr></thead>
        <tbody>
          @for (a of agendamentos(); track a.id) {
            <tr>
              <td><strong>{{ a.dataHoraInicio | date:'HH:mm' }}</strong>–{{ a.dataHoraFim | date:'HH:mm' }}
                @if (a.encaixe) { <span class="badge">encaixe</span> }</td>
              <td>{{ a.cliente.nome }}</td>
              <td>{{ a.servico.nome }}</td>
              <td>{{ a.profissional.nome }}</td>
              <td><span class="badge" [class]="'badge ' + a.status">{{ a.status }}</span></td>
              <td class="linha" style="justify-content:flex-end">
                @if (a.status === 'AGENDADO') { <button class="mini" (click)="status(a, 'CONFIRMADO')">Confirmar</button> }
                @if (a.status === 'AGENDADO' || a.status === 'CONFIRMADO') {
                  <button class="mini" (click)="status(a, 'CONCLUIDO')">Concluir</button>
                  <button class="mini" (click)="status(a, 'FALTOU')">Faltou</button>
                  <button class="mini perigo" (click)="status(a, 'CANCELADO')">Cancelar</button>
                }
              </td>
            </tr>
          } @empty { <tr><td colspan="6" class="suave">Nenhum atendimento neste dia.</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class AgendaComponent implements OnInit {
  private http = inject(HttpClient);

  data = hoje();
  filtroProfissional: number | null = null;
  agendamentos = signal<Agendamento[]>([]);
  clientes = signal<Cliente[]>([]);
  profissionais = signal<Profissional[]>([]);
  servicos = signal<Servico[]>([]);
  form = signal<{ clienteId: number | null; profissionalId: number | null; servicoId: number | null; inicio: string; encaixe: boolean } | null>(null);
  erro = signal('');
  salvando = signal(false);

  ngOnInit() {
    this.http.get<Cliente[]>(`${API}/clientes`).subscribe(l => this.clientes.set(l.filter(c => c.ativo !== false)));
    this.http.get<Profissional[]>(`${API}/profissionais`).subscribe(l => this.profissionais.set(l.filter(p => p.ativo !== false)));
    this.http.get<Servico[]>(`${API}/servicos`).subscribe(l => this.servicos.set(l.filter(s => s.ativo !== false)));
    this.carregar();
  }

  carregar() {
    let params = new HttpParams().set('de', this.data).set('ate', this.data);
    if (this.filtroProfissional) params = params.set('profissionalId', this.filtroProfissional);
    this.http.get<Agendamento[]>(`${API}/agendamentos`, { params }).subscribe({
      next: l => this.agendamentos.set(l),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }

  mudarDia(delta: number) {
    const d = new Date(this.data + 'T12:00:00');
    d.setDate(d.getDate() + delta);
    this.data = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
    this.carregar();
  }

  novo() {
    this.erro.set('');
    this.form.set({ clienteId: null, profissionalId: this.filtroProfissional, servicoId: null, inicio: `${this.data}T09:00`, encaixe: false });
  }

  salvar() {
    const f = this.form();
    if (!f || !f.clienteId || !f.profissionalId || !f.servicoId) return;
    const corpo: AgendamentoRequest = { ...f, clienteId: f.clienteId, profissionalId: f.profissionalId, servicoId: f.servicoId };
    this.salvando.set(true);
    this.erro.set('');
    this.http.post(`${API}/agendamentos`, corpo).subscribe({
      next: () => { this.salvando.set(false); this.data = f.inicio.slice(0, 10); this.form.set(null); this.carregar(); },
      error: e => { this.salvando.set(false); this.erro.set(mensagemErro(e)); },
    });
  }

  status(a: Agendamento, status: StatusAgendamento) {
    if (status === 'CANCELADO' && !window.confirm('Cancelar este agendamento?')) return;
    this.erro.set('');
    this.http.patch(`${API}/agendamentos/${a.id}/status`, { status }).subscribe({
      next: () => this.carregar(),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }
}
