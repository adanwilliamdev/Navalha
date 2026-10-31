import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { mensagemErro } from '../../core/erro';
import { Agendamento, AgendamentoRequest, Cliente, Profissional, Servico, StatusAgendamento } from '../../core/models';
import { API } from '../../core/api';
import { IconeComponent } from '../../shared/icone.component';
import { statusRotulo } from '../../core/rotulos';

function hoje(): string {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

@Component({
  selector: 'app-agenda',
  standalone: true,
  imports: [FormsModule, DatePipe, IconeComponent],
  template: `
    <header class="topo">
      <div>
        <h1>Agenda</h1>
        <p class="sub primeira-maiuscula">{{ data | date:"EEEE, d 'de' MMMM" }}</p>
      </div>
      <div class="acoes">
        <button class="icone-btn" type="button" aria-label="Dia anterior" (click)="mudarDia(-1)"><app-icone nome="esquerda" /></button>
        <input type="date" aria-label="Data" [(ngModel)]="data" (ngModelChange)="carregar()">
        <button class="icone-btn" type="button" aria-label="Próximo dia" (click)="mudarDia(1)"><app-icone nome="direita" /></button>
        <select aria-label="Profissional" [(ngModel)]="filtroProfissional" (ngModelChange)="carregar()">
          <option [ngValue]="null">Todas as profissionais</option>
          @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
        </select>
        <button class="primario" (click)="novo()"><app-icone nome="mais" /> Agendar</button>
      </div>
    </header>

    @if (erro()) { <div class="erro" role="alert">{{ erro() }}</div> }

    @if (form(); as f) {
      <form class="card" (ngSubmit)="salvar()">
        <h2>Novo agendamento</h2>
        <div class="form-grid">
          <div class="campo"><label for="ag-cliente">Cliente *</label>
            <select id="ag-cliente" name="cliente" [(ngModel)]="f.clienteId" required>
              <option [ngValue]="null">Selecione…</option>
              @for (c of clientes(); track c.id) { <option [ngValue]="c.id">{{ c.nome }}</option> }
            </select></div>
          <div class="campo"><label for="ag-prof">Profissional *</label>
            <select id="ag-prof" name="profissional" [(ngModel)]="f.profissionalId" required>
              <option [ngValue]="null">Selecione…</option>
              @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
            </select></div>
          <div class="campo"><label for="ag-serv">Serviço *</label>
            <select id="ag-serv" name="servico" [(ngModel)]="f.servicoId" required>
              <option [ngValue]="null">Selecione…</option>
              @for (s of servicos(); track s.id) { <option [ngValue]="s.id">{{ s.nome }} ({{ s.duracaoMinutos }} min)</option> }
            </select></div>
          <div class="campo"><label for="ag-inicio">Data e hora *</label>
            <input id="ag-inicio" type="datetime-local" name="inicio" [(ngModel)]="f.inicio" required></div>
        </div>
        <div class="campo">
          <label for="ag-encaixe"><input id="ag-encaixe" type="checkbox" name="encaixe" [(ngModel)]="f.encaixe"> Encaixe: permite atender junto com outra cliente da mesma profissional</label>
        </div>
        <div class="form-acoes">
          <button class="primario" [disabled]="salvando()">{{ salvando() ? 'Salvando…' : 'Agendar' }}</button>
          <button type="button" (click)="form.set(null); erro.set('')">Cancelar</button>
        </div>
      </form>
    }

    <ul class="dia">
      @for (a of agendamentos(); track a.id) {
        <li class="atend" [class.apagado]="a.status === 'CANCELADO' || a.status === 'FALTOU'">
          <div class="hora">
            <strong>{{ a.dataHoraInicio | date:'HH:mm' }}</strong>
            <small>até {{ a.dataHoraFim | date:'HH:mm' }}</small>
          </div>
          <div class="quem">
            <h3>{{ a.cliente.nome }}</h3>
            <p class="suave">{{ a.servico.nome }} com {{ a.profissional.nome }}</p>
          </div>
          <div class="marcas">
            @if (a.encaixe) { <span class="badge encaixe">Encaixe</span> }
            @if (a.googleEventId) { <span class="badge google" title="Evento criado no Google Agenda">Google</span> }
            <span [class]="'badge ' + a.status">{{ rotulo(a.status) }}</span>
          </div>
          <div class="botoes">
            @if (a.status === 'AGENDADO') { <button class="mini" (click)="status(a, 'CONFIRMADO')">Confirmar</button> }
            @if (a.status === 'AGENDADO' || a.status === 'CONFIRMADO') {
              <button class="mini primario" (click)="status(a, 'CONCLUIDO')">Concluir</button>
              <button class="mini" (click)="status(a, 'FALTOU')">Faltou</button>
              <button class="mini perigo" (click)="status(a, 'CANCELADO')">Cancelar</button>
            }
          </div>
        </li>
      } @empty {
        <li class="card vazio">Nenhum atendimento neste dia. Use “Agendar” para marcar o primeiro.</li>
      }
    </ul>
  `,
  styles: [`
    .dia { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: .8rem; }
    .atend {
      display: grid; grid-template-columns: 5.6rem 1fr auto auto; align-items: center; gap: 1.1rem;
      padding: .9rem 1.2rem .9rem .9rem; border-radius: 32px 12px 32px 12px;
      background: var(--vidro); border: var(--borda-vidro); box-shadow: var(--sombra);
      -webkit-backdrop-filter: blur(16px); backdrop-filter: blur(16px);
      transition: transform .25s, background .25s;
    }
    .atend:hover { background: #fff; transform: translateX(3px); }
    .atend.apagado { opacity: .62; }
    .hora {
      display: flex; flex-direction: column; align-items: center; justify-content: center; padding: .7rem .4rem;
      border-radius: 26px 8px 26px 8px; background: linear-gradient(145deg, var(--rosa-claro), var(--lilas-claro)); color: var(--rosa-forte);
    }
    .hora strong { font-family: var(--fonte-titulo); font-variation-settings: 'SOFT' 100; font-size: 1.45rem; font-weight: 500; line-height: 1.1; }
    .hora small { color: var(--texto-suave); font-size: .75rem; }
    .quem h3 { margin-bottom: .1rem; }
    .marcas { display: flex; gap: .4rem; flex-wrap: wrap; justify-content: flex-end; }
    .botoes { display: flex; gap: .4rem; flex-wrap: wrap; justify-content: flex-end; }
    @media (max-width: 760px) {
      .atend { grid-template-columns: 5rem 1fr; border-radius: 28px 10px 28px 10px; }
      .marcas, .botoes { grid-column: 1 / -1; justify-content: flex-start; }
    }
  `],
})
export class AgendaComponent implements OnInit {
  readonly rotulo = statusRotulo;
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
