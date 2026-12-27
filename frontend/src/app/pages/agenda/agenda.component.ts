import { dialogo } from '../../shared/dialogo';
import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { mensagemErro } from '../../core/erro';
import { Agendamento, AgendamentoRequest, Cliente, Profissional, Servico, StatusAgendamento } from '../../core/models';
import { API } from '../../core/api';
import { IconeComponent } from '../../shared/icone.component';
import { AuthService } from '../../core/auth.service';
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
        <select aria-label="Barbeiro" [(ngModel)]="filtroProfissional" (ngModelChange)="carregar()">
          <option [ngValue]="null">Todos os barbeiros</option>
          @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
        </select>
        <button class="primario" (click)="novo()"><app-icone nome="mais" /> Agendar</button>
      </div>
    </header>

    @if (erro()) { <div class="erro" role="alert">{{ erro() }}</div> }

    @if (form(); as f) {
      <form class="card" (ngSubmit)="salvar()">
        <h2>{{ editandoId ? 'Remarcar agendamento' : 'Novo agendamento' }}</h2>
        <div class="form-grid">
          <div class="campo"><label for="ag-cliente">Cliente *</label>
            <button type="button" class="mini" (click)="novoCliente()">+ Novo cliente</button>
            <input type="search" name="buscaCliente" aria-label="Buscar cliente" placeholder="Buscar por nome ou telefone" [(ngModel)]="busca">
            <select id="ag-cliente" name="cliente" [(ngModel)]="f.clienteId" required>
              <option [ngValue]="null">Selecione…</option>
              @for (c of filtrados(f.clienteId); track c.id) { <option [ngValue]="c.id">{{ c.nome }}</option> }
            </select></div>
          <div class="campo"><label for="ag-prof">Barbeiro *</label>
            <select id="ag-prof" name="profissional" [(ngModel)]="f.profissionalId" (ngModelChange)="livres.set([]); semLivres.set(false)" required>
              <option [ngValue]="null">Selecione…</option>
              @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
            </select></div>
          <div class="campo"><label for="ag-serv">Serviço *</label>
            <select id="ag-serv" name="servico" [(ngModel)]="f.servicoId" (ngModelChange)="livres.set([]); semLivres.set(false)" required>
              <option [ngValue]="null">Selecione…</option>
              @for (s of servicos(); track s.id) { <option [ngValue]="s.id">{{ s.nome }} ({{ s.duracaoMinutos }} min)</option> }
            </select></div>
          <div class="campo"><label for="ag-inicio">Data e hora *</label>
            <input id="ag-inicio" type="datetime-local" name="inicio" [(ngModel)]="f.inicio" (ngModelChange)="livres.set([]); semLivres.set(false)" required></div>
        </div>
        @if (f.profissionalId && f.servicoId) {
          <div class="form-acoes">
            <button type="button" (click)="buscarLivres()">Ver horários livres</button>
            @for (h of livres(); track h) { <button type="button" class="mini" (click)="f.inicio = f.inicio.slice(0, 10) + 'T' + h">{{ h }}</button> }
            @if (semLivres()) { <span class="suave">Nenhum horário livre, ou barbeiro sem expediente cadastrado.</span> }
          </div>
        }
        <div class="campo">
          <label for="ag-encaixe"><input id="ag-encaixe" type="checkbox" name="encaixe" [(ngModel)]="f.encaixe"> Encaixe: permite atender junto com outro cliente do mesmo barbeiro</label>
        </div>
        <div class="form-acoes">
          <button class="primario" [disabled]="salvando()">{{ salvando() ? 'Salvando…' : (editandoId ? 'Salvar' : 'Agendar') }}</button>
          <button type="button" (click)="form.set(null); erro.set('')">Cancelar</button>
        </div>
      </form>
    }

    <div class="grade" aria-label="Agenda por barbeiro">
      <div class="horas"><b></b>@for (h of horas(); track h) { <span>{{ h }}h</span> }</div>
      @for (p of colunas(); track p.id) {
        <div class="coluna">
          <b>{{ p.nome }}</b>
          <div class="trilho" [style.height.px]="horas().length * 60" (click)="clicar($event, p)">
            @for (a of doBarbeiro(p); track a.id) {
              <button type="button" [class]="'bloco ' + a.status" [class.encaixado]="a.encaixe"
                [style.top.px]="minutos(a.dataHoraInicio) - horas()[0] * 60"
                [style.height.px]="minutos(a.dataHoraFim) - minutos(a.dataHoraInicio)"
                [title]="a.cliente.nome + ' · ' + a.servico.nome"
                (click)="$event.stopPropagation(); abrir(a)">
                {{ a.dataHoraInicio | date:'HH:mm' }} {{ a.cliente.nome }}
              </button>
            }
          </div>
        </div>
      }
    </div>

    <ul class="livro">
      @for (a of agendamentos(); track a.id) {
        <li class="atend" [id]="'atend-' + a.id" [class.apagado]="a.status === 'CANCELADO' || a.status === 'FALTOU'" [class.agora]="emAndamento(a)">
          <div class="hora">
            <strong>{{ a.dataHoraInicio | date:'HH:mm' }}</strong>
            <small>até {{ a.dataHoraFim | date:'HH:mm' }}</small>
          </div>
          <div class="quem">
            <h3>{{ a.cliente.nome }}</h3>
            <p class="suave">{{ a.servico.nome }} com {{ a.profissional.nome }}</p>
          </div>
          <div class="marcas">
            @if (emAndamento(a)) { <span class="badge agora">Na cadeira</span> }
            @if (a.encaixe) { <span class="badge encaixe">Encaixe</span> }
            @if (a.googleEventId) { <span class="badge google" title="Evento criado no Google Agenda">Google</span> }
            <span [class]="'badge ' + a.status">{{ rotulo(a.status) }}</span>
          </div>
          <div class="botoes">
            @if (a.status === 'AGENDADO') { <button class="mini" (click)="status(a, 'CONFIRMADO')">Confirmar</button> }
            @if (a.status === 'AGENDADO' || a.status === 'CONFIRMADO') {
              <button class="mini" (click)="editar(a)">Remarcar</button>
              <button class="mini primario" (click)="status(a, 'CONCLUIDO')">Concluir</button>
              <button class="mini" (click)="status(a, 'FALTOU')">Faltou</button>
              <button class="mini perigo" (click)="status(a, 'CANCELADO')">Cancelar</button>
            }
            @if (a.status === 'CONCLUIDO' && auth.isAdmin()) {
              <button class="mini" (click)="estornar(a)">Estornar</button>
            }
            @if (a.status === 'CANCELADO' || a.status === 'FALTOU') {
              <button class="mini" (click)="status(a, 'AGENDADO')">Reativar</button>
            }
          </div>
        </li>
      } @empty {
        <li class="atend estado-vazio">
          <span class="ico"><app-icone nome="agenda" /></span>
          <strong>Nenhum atendimento neste dia</strong>
          <p>Use “Agendar” para marcar o primeiro horário.</p>
        </li>
      }
    </ul>
  `,
  styles: [`
    /* a agenda é uma lista de horários: linhas finas, hora à esquerda */
    .grade { display: flex; overflow-x: auto; margin-bottom: 1.25rem; background: var(--superficie); border: 1px solid var(--borda); border-radius: var(--raio-g); }
    .grade b { display: block; height: 2.4rem; padding: .5rem; font-size: .85rem; white-space: nowrap; }
    .horas { flex: none; width: 3.2rem; }
    .horas span { display: block; height: 60px; padding-left: .6rem; font-size: .72rem; color: var(--texto-suave); }
    .coluna { flex: 1; min-width: 9rem; border-left: 1px solid var(--borda); }
    .trilho { position: relative; cursor: copy; background: repeating-linear-gradient(transparent 0 59px, var(--borda) 59px 60px); }
    .bloco { position: absolute; left: 3px; right: 3px; min-height: 22px; overflow: hidden; display: block; text-align: left; padding: 2px 6px; font-size: .75rem; line-height: 1.3; background: #fef3c7; border: 0; border-left: 3px solid var(--acento); }
    .bloco.CONFIRMADO { background: #e2e8f0; border-color: var(--marinho); }
    .bloco.CONCLUIDO { background: #dcfce7; border-color: var(--ok); }
    .bloco.encaixado { left: 35%; z-index: 1; }
    .livro { list-style: none; margin: 0; padding: 0; overflow: hidden; background: var(--superficie); border: 1px solid var(--borda); border-radius: var(--raio-g); box-shadow: var(--sombra); }
    .atend {
      position: relative; display: grid; grid-template-columns: 6rem 1fr auto auto; align-items: center; gap: 1.1rem;
      padding: 1rem 1.25rem 1rem 1.4rem; border-top: 1px solid #f1f5f9; transition: background .15s;
    }
    .atend:first-child { border-top: 0; }
    .atend:hover { background: var(--fundo); }
    .atend.apagado { opacity: .6; }
    .atend.apagado .quem h3 { text-decoration: line-through; text-decoration-thickness: 1px; }
    .atend.agora { background: var(--acento-bruma); }
    .atend.agora::before { content: ''; position: absolute; left: 0; top: 0; bottom: 0; width: 3px; background: var(--acento); }
    .hora { display: flex; flex-direction: column; line-height: 1.15; }
    .hora strong { font-size: 1.3rem; font-weight: 700; font-variant-numeric: tabular-nums; letter-spacing: -.01em; }
    .hora small { color: var(--texto-suave); font-size: .75rem; margin-top: .15rem; }
    .quem h3 { margin-bottom: .1rem; }
    .marcas { display: flex; gap: .4rem; flex-wrap: wrap; justify-content: flex-end; }
    .botoes { display: flex; gap: .4rem; flex-wrap: wrap; justify-content: flex-end; }
    .atend.estado-vazio { display: flex; border: 0; }
    .atend.estado-vazio:hover { background: transparent; }
    @media (max-width: 760px) {
      .atend { grid-template-columns: 5rem 1fr; padding: .9rem 1rem .9rem 1.2rem; }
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

  /** Atendimento acontecendo agora (hoje, entre início e fim, ainda não encerrado). */
  emAndamento(a: Agendamento): boolean {
    if (a.status !== 'AGENDADO' && a.status !== 'CONFIRMADO') return false;
    const agora = Date.now();
    return new Date(a.dataHoraInicio).getTime() <= agora && agora < new Date(a.dataHoraFim).getTime();
  }

  mudarDia(delta: number) {
    const d = new Date(this.data + 'T12:00:00');
    d.setDate(d.getDate() + delta);
    this.data = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
    this.carregar();
  }

  editandoId: number | null = null;
  auth = inject(AuthService);
  busca = '';

  async novoCliente() {
    const r = await dialogo('Novo cliente', ['Nome', 'Telefone']);
    if (!r?.[0]) return;
    this.http.post<Cliente>(`${API}/clientes`, { nome: r[0], telefone: r[1] }).subscribe({
      next: c => {
        this.clientes.update(l => [...l, c]);
        this.busca = '';
        this.form.update(f => f && { ...f, clienteId: c.id! });
      },
      error: e => this.erro.set(mensagemErro(e)),
    });
  }

  filtrados(atual: number | null): Cliente[] {
    const q = this.busca.trim().toLowerCase();
    return this.clientes().filter(c => !q || c.id === atual || `${c.nome} ${c.telefone ?? ''}`.toLowerCase().includes(q));
  }

  colunas(): Profissional[] {
    return this.profissionais().filter(p => !this.filtroProfissional || p.id === this.filtroProfissional);
  }

  doBarbeiro(p: Profissional): Agendamento[] {
    return this.agendamentos().filter(a => a.profissional.id === p.id && a.status !== 'CANCELADO' && a.status !== 'FALTOU');
  }

  minutos(dataHora: string): number {
    return Number(dataHora.slice(11, 13)) * 60 + Number(dataHora.slice(14, 16));
  }

  /** Das 8h às 20h, ampliando se houver atendimento fora disso. */
  horas(): number[] {
    const l = this.agendamentos();
    const de = Math.min(8, ...l.map(a => Math.floor(this.minutos(a.dataHoraInicio) / 60)));
    const ate = Math.max(20, ...l.map(a => Math.ceil(this.minutos(a.dataHoraFim) / 60)));
    return Array.from({ length: ate - de }, (_, i) => de + i);
  }

  clicar(e: MouseEvent, p: Profissional) {
    const y = e.clientY - (e.currentTarget as HTMLElement).getBoundingClientRect().top;
    const m = this.horas()[0] * 60 + Math.floor(y / 30) * 30;
    const hora = `${String(Math.floor(m / 60)).padStart(2, '0')}:${String(m % 60).padStart(2, '0')}`;
    this.novo();
    this.form.update(f => ({ ...f!, profissionalId: p.id!, inicio: `${this.data}T${hora}` }));
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  abrir(a: Agendamento) {
    document.getElementById('atend-' + a.id)?.scrollIntoView({ behavior: 'smooth', block: 'center' });
  }

  async estornar(a: Agendamento) {
    if (!(await dialogo('Estornar? A receita e a comissão serão apagadas e os insumos voltam ao estoque.'))) return;
    this.http.post(`${API}/agendamentos/${a.id}/estorno`, {}).subscribe({
      next: () => this.carregar(),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }

  editar(a: Agendamento) {
    this.erro.set('');
    this.editandoId = a.id;
    this.livres.set([]);
    this.semLivres.set(false);
    this.form.set({ clienteId: a.cliente.id!, profissionalId: a.profissional.id!, servicoId: a.servico.id!,
      inicio: a.dataHoraInicio.slice(0, 16), encaixe: a.encaixe });
  }

  livres = signal<string[]>([]);
  semLivres = signal(false);

  buscarLivres() {
    const f = this.form()!;
    const params = new HttpParams().set('profissionalId', f.profissionalId!).set('servicoId', f.servicoId!)
      .set('data', f.inicio.slice(0, 10));
    this.http.get<string[]>(`${API}/horarios/livres`, { params }).subscribe({
      next: l => { this.livres.set(l); this.semLivres.set(!l.length); },
      error: e => this.erro.set(mensagemErro(e)),
    });
  }

  novo() {
    this.busca = '';
    this.livres.set([]);
    this.semLivres.set(false);
    this.editandoId = null;
    this.erro.set('');
    this.form.set({ clienteId: null, profissionalId: this.filtroProfissional, servicoId: null, inicio: `${this.data}T09:00`, encaixe: false });
  }

  salvar() {
    const f = this.form();
    if (!f || !f.clienteId || !f.profissionalId || !f.servicoId) return;
    const corpo: AgendamentoRequest = { ...f, clienteId: f.clienteId, profissionalId: f.profissionalId, servicoId: f.servicoId };
    this.salvando.set(true);
    this.erro.set('');
    const req = this.editandoId
      ? this.http.put(`${API}/agendamentos/${this.editandoId}`, corpo)
      : this.http.post(`${API}/agendamentos`, corpo);
    req.subscribe({
      next: () => { this.salvando.set(false); this.data = f.inicio.slice(0, 10); this.form.set(null); this.carregar(); },
      error: e => { this.salvando.set(false); this.erro.set(mensagemErro(e)); },
    });
  }

  async status(a: Agendamento, status: StatusAgendamento) {
    if (status === 'CONCLUIDO' && !(await dialogo('Concluir o atendimento? Isso não pode ser desfeito.'))) return;
    if (status === 'CANCELADO' && !(await dialogo('Cancelar este agendamento?'))) return;
    this.erro.set('');
    this.http.patch(`${API}/agendamentos/${a.id}/status`, { status }).subscribe({
      next: () => this.carregar(),
      error: e => this.erro.set(mensagemErro(e)),
    });
  }
}
