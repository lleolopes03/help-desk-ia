import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Perfil } from '../../core/auth/sessao';
import { UsuarioCriado } from '../../core/auth/auth.api';

export interface NovoUsuario {
  nome: string;
  email: string;
  senha: string;
  perfil: Perfil;
}

@Injectable({ providedIn: 'root' })
export class UsuariosApi {
  private readonly http = inject(HttpClient);

  criar(usuario: NovoUsuario): Observable<UsuarioCriado> {
    return this.http.post<UsuarioCriado>('/usuarios', usuario);
  }
}
