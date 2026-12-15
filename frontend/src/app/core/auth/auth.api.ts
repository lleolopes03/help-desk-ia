import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { TokenResponse } from './sessao';

export interface NovoCadastro {
  nome: string;
  email: string;
  senha: string;
}

export interface UsuarioCriado {
  id: number;
  nome: string;
  email: string;
  perfil: string;
}

/** Só HTTP: nada de estado de sessão aqui. */
@Injectable({ providedIn: 'root' })
export class AuthApi {
  private readonly http = inject(HttpClient);

  login(email: string, senha: string): Observable<TokenResponse> {
    return this.http.post<TokenResponse>('/auth/login', { email, senha });
  }

  cadastrar(dados: NovoCadastro): Observable<UsuarioCriado> {
    return this.http.post<UsuarioCriado>('/auth/cadastro', dados);
  }
}
