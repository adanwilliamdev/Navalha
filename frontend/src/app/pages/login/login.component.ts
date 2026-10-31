import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { mensagemErro } from '../../core/erro';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="centro">
      <form class="card caixa" (ngSubmit)="entrar()">
        <h1>✦ Lumina ERP</h1>
        @if (erro()) { <div class="erro">{{ erro() }}</div> }
        <div class="campo">
          <label for="email">E-mail</label>
          <input id="email" name="email" type="email" [(ngModel)]="email" required autocomplete="username">
        </div>
        <div class="campo">
          <label for="senha">Senha</label>
          <input id="senha" name="senha" type="password" [(ngModel)]="senha" required autocomplete="current-password">
        </div>
        <button class="primario" style="width:100%" [disabled]="carregando()">
          {{ carregando() ? 'Entrando…' : 'Entrar' }}
        </button>
      </form>
    </div>
  `,
  styles: [`
    .centro { min-height: 100vh; display: grid; place-items: center; }
    .caixa { width: 360px; }
    h1 { text-align: center; color: var(--roxo-escuro); }
  `],
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  email = '';
  senha = '';
  erro = signal('');
  carregando = signal(false);

  entrar() {
    this.erro.set('');
    this.carregando.set(true);
    this.auth.login(this.email, this.senha).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: e => { this.erro.set(mensagemErro(e)); this.carregando.set(false); },
    });
  }
}
