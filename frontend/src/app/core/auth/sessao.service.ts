import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { AuthApi } from './auth.api';
import { decodificarJwt } from './jwt';
import { PERFIS_QUE_ATENDEM, Sessao } from './sessao';
import { SessaoStorage } from './sessao.storage';

/** Dono do estado de login: quem está logado, com qual perfil, e até quando. */
@Injectable({ providedIn: 'root' })
export class SessaoService {
  private readonly api = inject(AuthApi);
  private readonly storage = inject(SessaoStorage);

  private readonly estado = signal<Sessao | null>(this.storage.ler());

  readonly sessao = this.estado.asReadonly();
  readonly perfil = computed(() => this.estado()?.perfil ?? null);
  readonly atendeChamados = computed(() => {
    const perfil = this.perfil();
    return perfil !== null && PERFIS_QUE_ATENDEM.includes(perfil);
  });

  entrar(email: string, senha: string): Observable<void> {
    return this.api.login(email, senha).pipe(
      map((resposta) => this.criarSessao(resposta.token)),
      tap((sessao) => {
        this.storage.salvar(sessao);
        this.estado.set(sessao);
      }),
      map(() => undefined),
    );
  }

  sair(): void {
    this.storage.limpar();
    this.estado.set(null);
  }

  /** Consulta pura (sem escrever no estado), para poder ser chamada de dentro de templates e computed. */
  estaAutenticado(): boolean {
    const sessao = this.estado();
    return sessao !== null && sessao.expiraEm > Date.now();
  }

  /** Token a enviar nas requisições, ou nulo se não há sessão válida. */
  tokenValido(): string | null {
    return this.estaAutenticado() ? this.estado()!.token : null;
  }

  private criarSessao(token: string): Sessao {
    const payload = decodificarJwt(token);
    if (payload === null) {
      throw new Error('O servidor devolveu um token ilegível.');
    }
    return { token, ...payload };
  }
}
