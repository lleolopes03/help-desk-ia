import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SessaoService } from '../../core/auth/sessao.service';
import { ErroApi } from '../../core/http/erro-api';
import { NotificacaoService } from '../../core/notificacao/notificacao.service';
import { Chamado, ROTULO_CATEGORIA, ROTULO_STATUS, ROTULO_URGENCIA, StatusChamado, TRANSICOES } from './chamado.model';
import { ChamadosApi } from './chamados.api';
import { StatusBadge } from './status-badge';

@Component({
  selector: 'app-detalhe-chamado',
  imports: [RouterLink, DatePipe, StatusBadge],
  templateUrl: './detalhe-chamado.page.html',
})
export class DetalheChamadoPage implements OnInit {
  private readonly api = inject(ChamadosApi);
  private readonly sessao = inject(SessaoService);
  private readonly notificacoes = inject(NotificacaoService);

  /** Vem do parâmetro :id da rota (binding de rota). */
  readonly id = input.required<string>();

  protected readonly chamado = signal<Chamado | null>(null);
  protected readonly carregando = signal(true);
  protected readonly atualizando = signal(false);
  protected readonly erro = signal<string | null>(null);

  /** Só quem atende vê as ações, e só as que partem do status atual. */
  protected readonly acoes = computed(() => {
    const chamado = this.chamado();
    return chamado !== null && this.sessao.atendeChamados() ? TRANSICOES[chamado.status] : [];
  });

  protected readonly rotuloStatus = ROTULO_STATUS;
  protected readonly rotuloCategoria = ROTULO_CATEGORIA;
  protected readonly rotuloUrgencia = ROTULO_URGENCIA;

  ngOnInit(): void {
    this.api.detalhar(Number(this.id())).subscribe({
      next: (chamado) => {
        this.chamado.set(chamado);
        this.carregando.set(false);
      },
      error: (erro: ErroApi) => {
        this.erro.set(erro.message);
        this.carregando.set(false);
      },
    });
  }

  protected mudarStatus(destino: StatusChamado): void {
    const chamado = this.chamado();
    if (chamado === null) {
      return;
    }
    this.atualizando.set(true);
    this.erro.set(null);
    this.api.mudarStatus(chamado.id, destino).subscribe({
      next: (atualizado) => {
        this.chamado.set(atualizado);
        this.atualizando.set(false);
        this.notificacoes.sucesso(`Status alterado para ${ROTULO_STATUS[atualizado.status]}.`);
      },
      error: (erro: ErroApi) => {
        this.erro.set(erro.message);
        this.atualizando.set(false);
      },
    });
  }
}
