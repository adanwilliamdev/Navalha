import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { API } from '../../core/api';
import { AuthService } from '../../core/auth.service';
import { mensagemErro } from '../../core/erro';
import { Profissional } from '../../core/models';

interface Dia { diaSemana: number; nome: string; ativo: boolean; inicio: string; fim: string; pausaInicio: string; pausaFim: string; }
interface Folga { id?: number; profissionalId: number | null; data: string; motivo: string; }

@Component({
  selector: 'app-horarios',
  standalone: true,
  imports: [FormsModule, DatePipe],
  template: `
    <header class="topo">
      <div><h1>Horários</h1><p class="sub">Expediente semanal e folgas.</p></div>
      <div class="acoes">
        <select aria-label="Barbeiro" [(ngModel)]="profissionalId" (ngModelChange)="carregarSemana()">
          @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
        </select>
      </div>
    </header>
    @if (aviso()) { <div class="erro" role="status">{{ aviso() }}</div> }

    <div class="card tabela-wrap">
      <table>
        <thead><tr><th>Dia</th><th>Entrada</th><th>Saída</th><th>Intervalo de</th><th>até</th></tr></thead>
        <tbody>
          @for (d of dias; track d.diaSemana) {
            <tr>
              <td><label><input type="checkbox" [(ngModel)]="d.ativo" [disabled]="!admin()"> {{ d.nome }}</label></td>
              <td><input type="time" [(ngModel)]="d.inicio" [disabled]="!d.ativo || !admin()"></td>
              <td><input type="time" [(ngModel)]="d.fim" [disabled]="!d.ativo || !admin()"></td>
              <td><input type="time" [(ngModel)]="d.pausaInicio" [disabled]="!d.ativo || !admin()"></td>
              <td><input type="time" [(ngModel)]="d.pausaFim" [disabled]="!d.ativo || !admin()"></td>
            </tr>
          }
        </tbody>
      </table>
      @if (admin()) { <div class="form-acoes"><button class="primario" (click)="salvar()">Salvar expediente</button></div> }
    </div>

    <div class="card">
      <h2>Folgas e feriados</h2>
      @if (admin()) {
        <div class="form-grid">
          <div class="campo"><label>Data</label><input type="date" [(ngModel)]="nova.data"></div>
          <div class="campo"><label>Quem</label>
            <select [(ngModel)]="nova.profissionalId">
              <option [ngValue]="null">Barbearia toda</option>
              @for (p of profissionais(); track p.id) { <option [ngValue]="p.id">{{ p.nome }}</option> }
            </select></div>
          <div class="campo"><label>Motivo</label><input [(ngModel)]="nova.motivo" maxlength="120"></div>
        </div>
        <div class="form-acoes"><button (click)="adicionar()" [disabled]="!nova.data">Adicionar folga</button></div>
      }
      <table>
        <tbody>
          @for (f of folgas(); track f.id) {
            <tr><td>{{ f.data | date:'dd/MM/yyyy' }}</td><td>{{ nome(f.profissionalId) }}</td><td>{{ f.motivo }}</td>
              <td>@if (admin()) { <button class="mini perigo" (click)="remover(f)">Excluir</button> }</td></tr>
          } @empty { <tr><td>Nenhuma folga marcada.</td></tr> }
        </tbody>
      </table>
    </div>
  `,
})
export class HorariosComponent implements OnInit {
  private http = inject(HttpClient);
  private auth = inject(AuthService);
  readonly admin = this.auth.isAdmin;
  profissionais = signal<Profissional[]>([]);
  folgas = signal<Folga[]>([]);
  aviso = signal('');
  profissionalId: number | null = null;
  dias: Dia[] = this.semanaVazia();
  nova: Folga = { profissionalId: null, data: '', motivo: '' };

  ngOnInit() {
    this.http.get<Profissional[]>(`${API}/profissionais`).subscribe(l => {
      this.profissionais.set(l);
      this.profissionalId = l[0]?.id ?? null;
      this.carregarSemana();
    });
    this.carregarFolgas();
  }

  carregarSemana() {
    this.aviso.set('');
    this.dias = this.semanaVazia();
    if (!this.profissionalId) return;
    this.http.get<Dia[]>(`${API}/horarios/expediente/${this.profissionalId}`).subscribe(l => {
      if (!l.length) this.aviso.set('Sem expediente cadastrado: a agenda aceita qualquer horário.');
      this.dias = this.semanaVazia().map(d => {
        const e = l.find(x => x.diaSemana === d.diaSemana);
        return e ? { ...d, ativo: true, inicio: e.inicio.slice(0, 5), fim: e.fim.slice(0, 5),
          pausaInicio: e.pausaInicio?.slice(0, 5) ?? '', pausaFim: e.pausaFim?.slice(0, 5) ?? '' } : d;
      });
    });
  }

  salvar() {
    const corpo = this.dias.filter(d => d.ativo).map(d => ({ diaSemana: d.diaSemana, inicio: d.inicio, fim: d.fim,
      pausaInicio: d.pausaInicio || null, pausaFim: d.pausaFim || null }));
    this.http.put(`${API}/horarios/expediente/${this.profissionalId}`, corpo).subscribe({
      next: () => this.aviso.set('Expediente salvo.'), error: e => this.aviso.set(mensagemErro(e)),
    });
  }

  adicionar() {
    this.http.post(`${API}/horarios/folgas`, this.nova).subscribe({
      next: () => { this.nova = { profissionalId: null, data: '', motivo: '' }; this.carregarFolgas(); },
      error: e => this.aviso.set(mensagemErro(e)),
    });
  }

  remover(f: Folga) {
    this.http.delete(`${API}/horarios/folgas/${f.id}`).subscribe(() => this.carregarFolgas());
  }

  nome(id: number | null) {
    return id === null ? 'Barbearia toda' : this.profissionais().find(p => p.id === id)?.nome ?? '';
  }

  private carregarFolgas() {
    this.http.get<Folga[]>(`${API}/horarios/folgas`).subscribe(l => this.folgas.set(l));
  }

  private semanaVazia(): Dia[] {
    return ['Segunda', 'Terça', 'Quarta', 'Quinta', 'Sexta', 'Sábado', 'Domingo'].map((nome, i) =>
      ({ diaSemana: i + 1, nome, ativo: false, inicio: '09:00', fim: '19:00', pausaInicio: '12:00', pausaFim: '13:00' }));
  }
}
