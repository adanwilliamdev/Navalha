import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { mensagemErro } from '../../core/erro';
import { LogoComponent } from '../../shared/logo.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, LogoComponent],
  template: `
    <div class="tela">
      <div class="moldura">
        <section class="arte" aria-hidden="true">
          <span class="poste"></span>
          <div class="texto">
            <app-logo [tamanho]="52" />
            <p class="frase">Agenda, clientes e caixa da sua barbearia, num só lugar.</p>
          </div>
        </section>

        <form class="formulario" (ngSubmit)="entrar()">
          <h1>Bem-vindo de volta</h1>
          <p class="sub">Entre para ver a agenda de hoje.</p>

          @if (erro()) { <div class="erro" role="alert">{{ erro() }}</div> }

          <div class="campo">
            <label for="email">E-mail</label>
            <input id="email" name="email" type="email" [(ngModel)]="email" required autocomplete="username" placeholder="voce@barbearia.com">
          </div>
          <div class="campo">
            <label for="senha">Senha</label>
            <input id="senha" name="senha" type="password" [(ngModel)]="senha" required autocomplete="current-password" placeholder="Sua senha">
          </div>
          <button class="primario entrar" [disabled]="carregando()">
            {{ carregando() ? 'Entrando…' : 'Entrar' }}
          </button>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .tela { min-height: 100vh; display: grid; place-items: center; padding: 1.25rem; }
    .moldura {
      width: min(960px, 100%); display: grid; grid-template-columns: 1.05fr 1fr; min-height: 560px;
      border-radius: 20px; overflow: hidden; background: var(--grafite);
      border: 1px solid rgba(201, 160, 95, .18); box-shadow: 0 40px 80px -40px rgba(0, 0, 0, .95);
    }

    /* painel de arte: o poste de barbeiro girando devagar, o único movimento da tela */
    .arte { position: relative; overflow: hidden; display: flex; align-items: flex-end; padding: 2.5rem; background: #12100e; }
    .poste {
      position: absolute; inset: 0;
      background:
        linear-gradient(180deg, rgba(18, 16, 14, .15) 0%, rgba(18, 16, 14, .94) 78%),
        repeating-linear-gradient(-45deg, #b23a30 0 28px, #efe4cf 28px 56px, #4f86aa 56px 84px, #efe4cf 84px 112px);
      background-size: 100% 100%, 100% 100%;
      opacity: .5;
      animation: girar 14s linear infinite;
    }
    @keyframes girar {
      from { background-position: 0 0, 0 0; }
      to { background-position: 0 0, 0 158.39px; }
    }
    .texto { position: relative; display: flex; flex-direction: column; gap: 1.2rem; }
    .frase { font-family: var(--fonte-titulo); font-size: clamp(2rem, 3.4vw, 2.7rem); line-height: 1.05; font-weight: 600; max-width: 14ch; color: var(--creme); }

    .formulario { padding: 3rem 2.75rem; display: flex; flex-direction: column; justify-content: center; }
    .formulario .sub { margin: .4rem 0 1.75rem; }
    .entrar { width: 100%; padding: .85rem; margin-top: .5rem; font-size: 1.02rem; }

    @media (max-width: 760px) {
      .moldura { grid-template-columns: 1fr; min-height: 0; border-radius: 16px; }
      .arte { padding: 1.6rem; min-height: 200px; }
      .frase { font-size: 1.7rem; }
      .formulario { padding: 2rem 1.5rem 2.25rem; }
    }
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
