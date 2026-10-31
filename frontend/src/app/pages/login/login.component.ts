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
      <section class="arte" aria-hidden="true">
        <div class="parede"></div>
        <div class="piso"></div>
        <div class="espelho">
          <div class="vidro">
            <app-logo class="gravado" [tamanho]="56" [texto]="false" />
            <p class="nome">Seu<br>Barbeiro</p>
            <p class="frase">Agenda, clientes e caixa da sua barbearia.</p>
            <i class="reflexo"></i>
            <i class="brilho"></i>
          </div>
        </div>
      </section>

      <main class="lado-form">
        <form class="formulario" (ngSubmit)="entrar()">
          <app-logo class="marca" [tamanho]="46" />
          <h1>Entrar</h1>
          <p class="sub">Veja a agenda de hoje e quem está na cadeira.</p>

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
      </main>
    </div>
  `,
  styles: [`
    .tela { min-height: 100vh; display: grid; grid-template-columns: minmax(0, 1.1fr) minmax(0, 1fr); }

    /* a cena: o espelho do posto de trabalho, pendurado na parede de ladrilho, acima do piso xadrez */
    .arte { position: relative; overflow: hidden; background: var(--marinho); min-height: 100vh; }
    .parede {
      position: absolute; inset: 0;
      background-image:
        linear-gradient(rgba(255, 255, 255, .06) 1px, transparent 1px),
        linear-gradient(90deg, rgba(255, 255, 255, .06) 1px, transparent 1px),
        radial-gradient(60% 55% at 50% 45%, rgba(54, 84, 128, .55), transparent 75%);
      background-size: 84px 84px, 84px 84px, 100% 100%;
    }
    .piso {
      position: absolute; left: -40%; right: -40%; bottom: 0; height: 52%;
      background: conic-gradient(var(--papel) 25%, var(--marinho) 0 50%, var(--papel) 0 75%, var(--marinho) 0) 0 0 / 120px 120px;
      transform: perspective(520px) rotateX(62deg); transform-origin: 50% 100%;
      -webkit-mask-image: linear-gradient(to top, #000 35%, transparent 100%);
      mask-image: linear-gradient(to top, #000 35%, transparent 100%);
    }

    /* moldura de aço escovado com topo em arco */
    .espelho {
      position: absolute; left: 50%; top: 47%; transform: translate(-50%, -50%);
      height: min(34rem, 76vh); aspect-ratio: 3 / 4.4; max-width: 80%; padding: 14px;
      border-radius: 50% 50% 14px 14px / 34% 34% 14px 14px;
      background: linear-gradient(140deg, #e6eaee 0%, #8e9aa8 35%, #f3f5f7 55%, #7c8896 100%);
      box-shadow: 0 34px 60px -10px rgba(0, 0, 0, .65), inset 0 0 0 1.5px rgba(255, 255, 255, .7);
    }
    /* o vidro, com a marca gravada */
    .vidro {
      position: relative; overflow: hidden; height: 100%;
      display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 1rem;
      padding: 2.5rem 1.5rem 2rem; text-align: center; color: #fff;
      border-radius: 50% 50% 8px 8px / 34% 34% 8px 8px;
      background: radial-gradient(120% 90% at 28% 16%, #3a5a88 0%, #1c3150 46%, #0f1b2e 100%);
      box-shadow: inset 0 0 0 3px #08101d, inset 0 0 50px rgba(0, 0, 0, .55);
    }
    .gravado { color: #fff; margin-top: 1.5rem; }
    .nome { font-size: clamp(2rem, 4.2vw, 2.9rem); line-height: 1; font-weight: 800; font-stretch: 125%; letter-spacing: -.015em; text-shadow: 0 2px 0 rgba(0, 0, 0, .35); }
    .frase { max-width: 14rem; color: var(--niquel); font-size: .95rem; }
    /* faixas de reflexo fixas */
    .reflexo {
      position: absolute; inset: -10% -20%; pointer-events: none;
      background: linear-gradient(115deg, transparent 36%, rgba(255, 255, 255, .09) 36% 45%, transparent 45% 51%, rgba(255, 255, 255, .06) 51% 55%, transparent 55%);
    }
    /* o único movimento: um clarão que cruza o vidro de tempos em tempos */
    .brilho {
      position: absolute; top: -10%; bottom: -10%; left: -50%; width: 38%; pointer-events: none;
      background: linear-gradient(100deg, transparent, rgba(255, 255, 255, .3), transparent);
      transform: skewX(-18deg); animation: clarao 7s ease-in-out 1.2s infinite;
    }
    @keyframes clarao { 0%, 55% { left: -50%; } 100% { left: 130%; } }

    .lado-form { display: grid; place-items: center; padding: 2rem 1.5rem; background: var(--ladrilho); }
    .formulario { width: min(23rem, 100%); }
    .marca { display: none; margin-bottom: 2.5rem; color: var(--marinho); }
    .formulario .sub { margin: .9rem 0 1.75rem; }
    .entrar { width: 100%; padding: .8rem; margin-top: .5rem; font-size: 1.02rem; }

    /* celular: o espelho some e a marca volta para o topo do formulário */
    @media (max-width: 800px) {
      .tela { grid-template-columns: 1fr; }
      .arte { display: none; }
      .marca { display: inline-flex; }
      .lado-form { align-items: start; padding: 2.5rem 1.25rem 2.5rem; }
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
