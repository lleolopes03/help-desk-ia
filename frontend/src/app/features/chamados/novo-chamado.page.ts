import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ErroApi } from '../../core/http/erro-api';
import { NotificacaoService } from '../../core/notificacao/notificacao.service';
import { aplicarErrosDoServidor } from '../../shared/erros-do-servidor';
import { mensagemDeErro } from '../../shared/mensagens-validacao';
import {
  CategoriaChamado,
  DESCRICAO_TAMANHO_MAXIMO,
  ROTULO_CATEGORIA,
  ROTULO_URGENCIA,
  NovoChamado,
  TITULO_TAMANHO_MAXIMO,
  Urgencia,
  opcoes,
} from './chamado.model';
import { ChamadosApi } from './chamados.api';

@Component({
  selector: 'app-novo-chamado',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './novo-chamado.page.html',
})
export class NovoChamadoPage {
  private readonly api = inject(ChamadosApi);
  private readonly roteador = inject(Router);
  private readonly notificacoes = inject(NotificacaoService);

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    titulo: ['', [Validators.required, Validators.maxLength(TITULO_TAMANHO_MAXIMO)]],
    descricao: ['', [Validators.required, Validators.maxLength(DESCRICAO_TAMANHO_MAXIMO)]],
    // Vazio = deixar a IA classificar.
    categoria: ['' as CategoriaChamado | ''],
    urgencia: ['' as Urgencia | ''],
  });
  protected readonly categorias = opcoes(ROTULO_CATEGORIA);
  protected readonly urgencias = opcoes(ROTULO_URGENCIA);
  protected readonly enviando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly erroDe = mensagemDeErro;

  protected abrir(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);
    this.api.abrir(this.paraEnvio()).subscribe({
      next: (chamado) => {
        this.notificacoes.sucesso(`Chamado #${chamado.id} aberto.`);
        void this.roteador.navigate(['/chamados', chamado.id]);
      },
      error: (erro: ErroApi) => {
        aplicarErrosDoServidor(this.formulario, erro);
        this.erro.set(Object.keys(erro.campos).length === 0 ? erro.message : null);
        this.enviando.set(false);
      },
    });
  }

  /** Campo vazio não vai no corpo: o servidor entende a ausência como pedido de classificação pela IA. */
  private paraEnvio(): NovoChamado {
    const { titulo, descricao, categoria, urgencia } = this.formulario.getRawValue();
    return {
      titulo,
      descricao,
      ...(categoria !== '' && { categoria }),
      ...(urgencia !== '' && { urgencia }),
    };
  }
}
