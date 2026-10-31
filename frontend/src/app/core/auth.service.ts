import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { Perfil, Sessao } from './models';
import { API } from './api';

const CHAVE = 'lumina.sessao';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  readonly sessao = signal<Sessao | null>(this.carregar());
  readonly logado = computed(() => this.sessao() !== null);
  readonly isAdmin = computed(() => this.temPerfil('ADMINISTRADORA'));

  login(email: string, senha: string) {
    return this.http.post<Sessao>(`${API}/auth/login`, { email, senha }).pipe(
      tap(s => {
        localStorage.setItem(CHAVE, JSON.stringify(s));
        this.sessao.set(s);
      })
    );
  }

  logout() {
    localStorage.removeItem(CHAVE);
    this.sessao.set(null);
    this.router.navigate(['/login']);
  }

  token(): string | null {
    return this.sessao()?.token ?? null;
  }

  temPerfil(perfil: Perfil): boolean {
    return this.sessao()?.perfis.includes(perfil) ?? false;
  }

  private carregar(): Sessao | null {
    try {
      const bruto = localStorage.getItem(CHAVE);
      return bruto ? (JSON.parse(bruto) as Sessao) : null;
    } catch {
      return null;
    }
  }
}
