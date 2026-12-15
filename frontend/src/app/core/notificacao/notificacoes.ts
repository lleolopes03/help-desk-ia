import { Component, inject } from '@angular/core';
import { NotificacaoService } from './notificacao.service';

@Component({
  selector: 'app-notificacoes',
  template: `
    <div class="notificacoes" aria-live="polite">
      @for (n of servico.notificacoes(); track n.id) {
        <div class="notificacao" [class.notificacao-erro]="n.tipo === 'erro'" [class.notificacao-sucesso]="n.tipo === 'sucesso'" role="status">
          <span>{{ n.texto }}</span>
          <button type="button" class="notificacao-fechar" aria-label="Fechar aviso" (click)="servico.fechar(n.id)">×</button>
        </div>
      }
    </div>
  `,
})
export class Notificacoes {
  protected readonly servico = inject(NotificacaoService);
}
