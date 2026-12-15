import { Injectable, signal } from '@angular/core';

export type TipoNotificacao = 'erro' | 'sucesso';

export interface Notificacao {
  id: number;
  tipo: TipoNotificacao;
  texto: string;
}

const DURACAO_EM_MS = 6000;

@Injectable({ providedIn: 'root' })
export class NotificacaoService {
  private proximoId = 1;
  private readonly lista = signal<Notificacao[]>([]);

  readonly notificacoes = this.lista.asReadonly();

  erro(texto: string): void {
    this.adicionar('erro', texto);
  }

  sucesso(texto: string): void {
    this.adicionar('sucesso', texto);
  }

  fechar(id: number): void {
    this.lista.update((atual) => atual.filter((notificacao) => notificacao.id !== id));
  }

  private adicionar(tipo: TipoNotificacao, texto: string): void {
    const id = this.proximoId++;
    this.lista.update((atual) => [...atual, { id, tipo, texto }]);
    setTimeout(() => this.fechar(id), DURACAO_EM_MS);
  }
}
