import { Component, input } from '@angular/core';

export type NomeIcone =
  | 'painel' | 'agenda' | 'clientes' | 'fichas' | 'profissionais' | 'servicos' | 'estoque' | 'financeiro'
  | 'usuarios' | 'conta' | 'sincronizar' | 'sair' | 'mais' | 'esquerda' | 'direita' | 'busca';

/** Ícones de traço arredondado, herdam a cor do texto (currentColor). */
@Component({
  selector: 'app-icone',
  standalone: true,
  template: `
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      @switch (nome()) {
        @case ('painel') { <rect x="3" y="3" width="7" height="9" rx="2.5"/><rect x="14" y="3" width="7" height="5" rx="2.5"/><rect x="14" y="12" width="7" height="9" rx="2.5"/><rect x="3" y="16" width="7" height="5" rx="2.5"/> }
        @case ('agenda') { <rect x="3" y="4.5" width="18" height="16.5" rx="5"/><path d="M8 2.5v4M16 2.5v4M3 10h18"/> }
        @case ('clientes') { <circle cx="9" cy="8" r="3.5"/><path d="M2.5 20c.6-3.6 3.4-5.5 6.5-5.5s5.9 1.9 6.5 5.5"/><path d="M16 4.7a3.5 3.5 0 0 1 0 6.6M18.5 14.9c1.7.7 2.8 2.3 3 4.1"/> }
        @case ('fichas') { <path d="M7 3h10a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z"/><path d="M9 8h6M9 12h6M9 16h3"/> }
        @case ('profissionais') { <path d="M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8L12 3Z"/><path d="M19 16l.7 1.8 1.8.7-1.8.7L19 21l-.7-1.8-1.8-.7 1.8-.7L19 16Z"/> }
        @case ('servicos') { <path d="M12 3s-6 6.4-6 11a6 6 0 0 0 12 0c0-4.6-6-11-6-11Z"/><path d="M9.5 14.5a2.5 2.5 0 0 0 2.5 2.5"/> }
        @case ('estoque') { <path d="M3.5 7.5 12 3l8.5 4.5v9L12 21l-8.5-4.5v-9Z"/><path d="M3.5 7.5 12 12l8.5-4.5M12 12v9"/> }
        @case ('financeiro') { <path d="M4 7.5A2.5 2.5 0 0 1 6.5 5H19v14H6.5A2.5 2.5 0 0 1 4 16.5v-9Z"/><path d="M19 9.5h-4a2 2 0 0 0 0 4h4"/> }
        @case ('usuarios') { <path d="M12 3 4.5 6v5.5c0 4.4 3.1 8.2 7.5 9.5 4.4-1.3 7.5-5.1 7.5-9.5V6L12 3Z"/><circle cx="12" cy="10" r="2.3"/><path d="M8 16.2c.9-1.6 2.3-2.4 4-2.4s3.1.8 4 2.4"/> }
        @case ('conta') { <circle cx="12" cy="8" r="4"/><path d="M4.5 20.5c.8-4 3.8-6 7.5-6s6.7 2 7.5 6"/> }
        @case ('sincronizar') { <path d="M20 11a8 8 0 0 0-14.5-4M4 4v4h4"/><path d="M4 13a8 8 0 0 0 14.5 4M20 20v-4h-4"/> }
        @case ('sair') { <path d="M9 21H6a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h3"/><path d="m16 17 5-5-5-5M21 12H9"/> }
        @case ('mais') { <path d="M12 5v14M5 12h14"/> }
        @case ('esquerda') { <path d="m15 18-6-6 6-6"/> }
        @case ('direita') { <path d="m9 18 6-6-6-6"/> }
        @case ('busca') { <circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/> }
      }
    </svg>
  `,
  styles: [`:host { display: inline-flex; width: 1.25em; height: 1.25em; flex: none; } svg { width: 100%; height: 100%; }`],
})
export class IconeComponent {
  nome = input.required<NomeIcone>();
}
