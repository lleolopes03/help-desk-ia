import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Perfil, ROTULO_PERFIL } from '../../core/auth/sessao';
import { ErroApi } from '../../core/http/erro-api';
import { NotificacaoService } from '../../core/notificacao/notificacao.service';
import { aplicarErrosDoServidor } from '../../shared/erros-do-servidor';
import { mensagemDeErro } from '../../shared/mensagens-validacao';
import { opcoes } from '../chamados/chamado.model';
import { SENHA_TAMANHO_MAXIMO, SENHA_TAMANHO_MINIMO } from './regras-de-senha';
import { UsuariosApi } from './usuarios.api';

const NOME_TAMANHO_MAXIMO = 120;
const EMAIL_TAMANHO_MAXIMO = 254;

/** Tela só para ADMIN (protegida por perfilGuard): cria usuários com o perfil escolhido. */
@Component({
  selector: 'app-novo-usuario',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './novo-usuario.page.html',
})
export class NovoUsuarioPage {
  private readonly api = inject(UsuariosApi);
  private readonly notificacoes = inject(NotificacaoService);

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    nome: ['', [Validators.required, Validators.maxLength(NOME_TAMANHO_MAXIMO)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(EMAIL_TAMANHO_MAXIMO)]],
    senha: ['', [Validators.required, Validators.minLength(SENHA_TAMANHO_MINIMO), Validators.maxLength(SENHA_TAMANHO_MAXIMO)]],
    perfil: ['ATENDENTE' as Perfil, [Validators.required]],
  });
  protected readonly perfis = opcoes(ROTULO_PERFIL);
  protected readonly enviando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly erroDe = mensagemDeErro;
  protected readonly senhaMinima = SENHA_TAMANHO_MINIMO;

  protected criar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);
    this.api.criar(this.formulario.getRawValue()).subscribe({
      next: (usuario) => {
        this.notificacoes.sucesso(`Usuário ${usuario.nome} criado como ${ROTULO_PERFIL[usuario.perfil as Perfil]}.`);
        this.formulario.reset({ perfil: 'ATENDENTE' });
        this.enviando.set(false);
      },
      error: (erro: ErroApi) => {
        aplicarErrosDoServidor(this.formulario, erro);
        this.erro.set(Object.keys(erro.campos).length === 0 ? erro.message : null);
        this.enviando.set(false);
      },
    });
  }
}
