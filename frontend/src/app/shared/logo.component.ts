import { Component, input } from '@angular/core';

let proximo = 0;

/** Marca do Seu Barbeiro: poste de barbeiro em latão + nome. */
@Component({
  selector: 'app-logo',
  standalone: true,
  template: `
    <svg [attr.width]="tamanho()" [attr.height]="tamanho()" viewBox="0 0 40 40" aria-hidden="true">
      <defs><clipPath [id]="id"><rect x="12" y="7" width="16" height="26" rx="8"/></clipPath></defs>
      <g [attr.clip-path]="'url(#' + id + ')'">
        <rect x="12" y="7" width="16" height="26" fill="#ffffff"/>
        <path d="M8 10 32 -2 32 4 8 16Z" fill="#be3027"/>
        <path d="M8 22 32 10 32 16 8 28Z" fill="#2c5f8e"/>
        <path d="M8 34 32 22 32 28 8 40Z" fill="#be3027"/>
        <rect x="15" y="7" width="3" height="26" fill="#fff" fill-opacity=".35"/>
      </g>
      <rect x="13" y="3" width="14" height="5" rx="1.5" fill="#b6bec6"/>
      <rect x="13" y="32" width="14" height="5" rx="1.5" fill="#b6bec6"/>
    </svg>
    @if (texto()) { <span class="nome" [style.font-size.px]="tamanho() * .5">Seu Barbeiro</span> }
  `,
  styles: [`
    :host { display: inline-flex; align-items: center; gap: .6rem; color: inherit; }
    .nome { font-weight: 800; font-stretch: 125%; line-height: 1; letter-spacing: -.01em; white-space: nowrap; }
  `],
})
export class LogoComponent {
  tamanho = input(38);
  texto = input(true);
  readonly id = `poste-${proximo++}`;
}
