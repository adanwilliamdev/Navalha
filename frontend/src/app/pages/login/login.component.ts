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
    <div class="tela">
      <div class="moldura">
        <section class="arte" aria-hidden="true">
          <span class="blob b1"></span>
          <span class="blob b2"></span>
          <span class="blob b3"></span>
          <div class="texto">
            <svg viewBox="0 0 40 40" width="46" height="46">
              <path d="M20 3S7 16.5 7 25a13 13 0 0 0 26 0C33 16.5 20 3 20 3Z" fill="#fff" fill-opacity=".92"/>
              <path d="M20 13s-5.5 6.2-5.5 10.2a5.5 5.5 0 0 0 11 0C25.5 19.2 20 13 20 13Z" fill="#c72d6b" fill-opacity=".55"/>
            </svg>
            <p class="frase">Agenda, clientes e caixa do seu salão, num só lugar.</p>
          </div>
        </section>

        <form class="formulario" (ngSubmit)="entrar()">
          <h1>Bem-vinda de volta</h1>
          <p class="sub">Entre para ver a agenda de hoje.</p>

          @if (erro()) { <div class="erro" role="alert">{{ erro() }}</div> }

          <div class="campo">
            <label for="email">E-mail</label>
            <input id="email" name="email" type="email" [(ngModel)]="email" required autocomplete="username" placeholder="voce@salao.com">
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
      border-radius: 44px; overflow: hidden; background: rgba(255, 255, 255, .78);
      -webkit-backdrop-filter: blur(20px); backdrop-filter: blur(20px);
      border: 1px solid #fff; box-shadow: 0 40px 80px -40px rgba(130, 40, 95, .5);
    }

    /* painel de arte: esmalte líquido em movimento */
    .arte { position: relative; overflow: hidden; display: flex; align-items: flex-end; padding: 2.5rem; color: #fff; background: linear-gradient(150deg, #e0487f 0%, #a8307a 50%, #6d4cc0 100%); }
    .blob { position: absolute; background: rgba(255, 255, 255, .2); animation: morfar 15s ease-in-out infinite alternate; }
    .b1 { width: 330px; height: 330px; top: -90px; right: -80px; background: rgba(255, 211, 194, .55); }
    .b2 { width: 260px; height: 260px; top: 34%; left: -90px; background: rgba(142, 111, 216, .55); animation-duration: 19s; animation-direction: alternate-reverse; }
    .b3 { width: 190px; height: 190px; bottom: 90px; right: 14%; background: rgba(255, 255, 255, .22); animation-duration: 12s; }
    @keyframes morfar {
      0% { border-radius: 60% 40% 55% 45% / 55% 45% 60% 40%; transform: translate(0, 0) rotate(0); }
      100% { border-radius: 40% 60% 45% 55% / 45% 60% 40% 55%; transform: translate(6%, -5%) rotate(28deg); }
    }
    .texto { position: relative; display: flex; flex-direction: column; gap: 1rem; }
    .frase { font-family: var(--fonte-titulo); font-variation-settings: 'SOFT' 100; font-size: clamp(1.7rem, 3vw, 2.2rem); line-height: 1.15; font-weight: 400; max-width: 16ch; }

    .formulario { padding: 3rem 2.75rem; display: flex; flex-direction: column; justify-content: center; }
    .formulario .sub { margin: .4rem 0 1.75rem; }
    .entrar { width: 100%; padding: .85rem; margin-top: .5rem; font-size: 1.02rem; }

    @media (max-width: 760px) {
      .moldura { grid-template-columns: 1fr; min-height: 0; border-radius: 32px; }
      .arte { padding: 1.6rem; min-height: 190px; }
      .frase { font-size: 1.4rem; }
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
