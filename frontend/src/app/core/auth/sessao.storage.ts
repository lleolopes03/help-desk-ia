import { Injectable } from '@angular/core';
import { Sessao } from './sessao';

const CHAVE = 'helpdesk.sessao';

/**
 * sessionStorage: sobrevive ao F5, mas some ao fechar a aba. Qualquer storage acessível por JavaScript
 * é exposto a XSS; a mitigação aqui é o escape automático do Angular e o uso de nenhum innerHTML.
 */
@Injectable({ providedIn: 'root' })
export class SessaoStorage {
  ler(): Sessao | null {
    const texto = sessionStorage.getItem(CHAVE);
    if (texto === null) {
      return null;
    }
    try {
      return JSON.parse(texto) as Sessao;
    } catch {
      this.limpar();
      return null;
    }
  }

  salvar(sessao: Sessao): void {
    sessionStorage.setItem(CHAVE, JSON.stringify(sessao));
  }

  limpar(): void {
    sessionStorage.removeItem(CHAVE);
  }
}
