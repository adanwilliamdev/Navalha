import { Component, input } from '@angular/core';

/** Marca do Seu Barbeiro: monograma de tesoura em âmbar + nome. */
@Component({
  selector: 'app-logo',
  standalone: true,
  template: `
    <svg [attr.width]="tamanho()" [attr.height]="tamanho()" viewBox="0 0 40 40" aria-hidden="true">
      <rect width="40" height="40" rx="10" fill="#f59e0b"/>
      <g fill="none" stroke="#0f172a" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" transform="translate(8 8) scale(1.0)">
        <circle cx="6" cy="6" r="3"/><circle cx="6" cy="18" r="3"/>
        <path d="M20 4 8.12 15.88M14.47 14.48 20 20M8.12 8.12 12 12"/>
      </g>
    </svg>
    @if (texto()) { <span class="nome" [style.font-size.px]="tamanho() * .45">Seu Barbeiro</span> }
  `,
  styles: [`
    :host { display: inline-flex; align-items: center; gap: .65rem; color: inherit; }
    .nome { font-weight: 700; line-height: 1; letter-spacing: -.02em; white-space: nowrap; }
  `],
})
export class LogoComponent {
  tamanho = input(38);
  texto = input(true);
}
