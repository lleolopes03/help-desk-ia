import { DatePipe } from '@angular/common';
import { Component, OnInit, WritableSignal, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { SessaoService } from '../../core/auth/sessao.service';
import { ErroApi } from '../../core/http/erro-api';
import { NotificacaoService } from '../../core/notificacao/notificacao.service';
import {
  CategoriaChamado,
  Chamado,
  ROTULO_CATEGORIA,
  ROTULO_ORIGEM,
  ROTULO_STATUS,
  ROTULO_URGENCIA,
  StatusChamado,
  TRANSICOES,
  Urgencia,
  opcoes,
} from './chamado.model';
import { ChamadosApi } from './chamados.api';
import { StatusBadge } from './status-badge';

@Component({
  selector: 'app-detalhe-chamado',
  imports: [RouterLink, DatePipe, ReactiveFormsModule, StatusBadge],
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
  protected readonly gerandoResumo = signal(false);
  protected readonly erro = signal<string | null>(null);

  protected readonly atende = this.sessao.atendeChamados;

  /** Só quem atende vê as ações, e só as que partem do status atual. */
  protected readonly acoes = computed(() => {
    const chamado = this.chamado();
    return chamado !== null && this.atende() ? TRANSICOES[chamado.status] : [];
  });

  /** O servidor recusa reclassificar chamado fechado (409); a tela nem oferece. */
  protected readonly podeClassificar = computed(() => {
    const chamado = this.chamado();
    return chamado !== null && chamado.status !== 'FECHADO' && this.atende();
  });

  protected readonly correcao = inject(NonNullableFormBuilder).group({
    categoria: ['OUTROS' as CategoriaChamado],
    urgencia: ['MEDIA' as Urgencia],
  });
  protected readonly categorias = opcoes(ROTULO_CATEGORIA);
  protected readonly urgencias = opcoes(ROTULO_URGENCIA);

  protected readonly rotuloStatus = ROTULO_STATUS;
  protected readonly rotuloCategoria = ROTULO_CATEGORIA;
  protected readonly rotuloUrgencia = ROTULO_URGENCIA;
  protected readonly rotuloOrigem = ROTULO_ORIGEM;

  ngOnInit(): void {
    this.api.detalhar(Number(this.id())).subscribe({
      next: (chamado) => {
        this.exibir(chamado);
        this.carregando.set(false);
      },
      error: (erro: ErroApi) => {
        this.erro.set(erro.message);
        this.carregando.set(false);
      },
    });
  }

  protected mudarStatus(destino: StatusChamado): void {
    this.atualizarCom(
      (chamado) => this.api.mudarStatus(chamado.id, destino),
      this.atualizando,
      (atualizado) => `Status alterado para ${ROTULO_STATUS[atualizado.status]}.`,
    );
  }

  protected corrigirClassificacao(): void {
    this.atualizarCom(
      (chamado) => this.api.corrigirClassificacao(chamado.id, this.correcao.getRawValue()),
      this.atualizando,
      () => 'Classificação atualizada.',
    );
  }

  protected gerarResumo(): void {
    this.atualizarCom((chamado) => this.api.resumir(chamado.id), this.gerandoResumo, () => 'Resumo gerado.');
  }

  /** Mesmo ciclo para toda ação do atendente: bloqueia o botão, aplica a resposta do servidor, avisa. */
  private atualizarCom(
    requisicao: (chamado: Chamado) => Observable<Chamado>,
    ocupado: WritableSignal<boolean>,
    mensagemDeSucesso: (atualizado: Chamado) => string,
  ): void {
    const chamado = this.chamado();
    if (chamado === null) {
      return;
    }
    ocupado.set(true);
    this.erro.set(null);
    requisicao(chamado).subscribe({
      next: (atualizado) => {
        this.exibir(atualizado);
        ocupado.set(false);
        this.notificacoes.sucesso(mensagemDeSucesso(atualizado));
      },
      error: (erro: ErroApi) => {
        this.erro.set(erro.message);
        ocupado.set(false);
      },
    });
  }

  private exibir(chamado: Chamado): void {
    this.chamado.set(chamado);
    this.correcao.setValue({ categoria: chamado.categoria, urgencia: chamado.urgencia });
  }
}
