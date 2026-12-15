import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthApi } from '../../core/auth/auth.api';
import { ErroApi } from '../../core/http/erro-api';
import { NotificacaoService } from '../../core/notificacao/notificacao.service';
import { aplicarErrosDoServidor } from '../../shared/erros-do-servidor';
import { mensagemDeErro } from '../../shared/mensagens-validacao';
import { SENHA_TAMANHO_MAXIMO, SENHA_TAMANHO_MINIMO } from '../usuarios/regras-de-senha';

const NOME_TAMANHO_MAXIMO = 120;
const EMAIL_TAMANHO_MAXIMO = 254;

@Component({
  selector: 'app-cadastro',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './cadastro.page.html',
})
export class CadastroPage {
  private readonly api = inject(AuthApi);
  private readonly roteador = inject(Router);
  private readonly notificacoes = inject(NotificacaoService);

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    nome: ['', [Validators.required, Validators.maxLength(NOME_TAMANHO_MAXIMO)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(EMAIL_TAMANHO_MAXIMO)]],
    senha: ['', [Validators.required, Validators.minLength(SENHA_TAMANHO_MINIMO), Validators.maxLength(SENHA_TAMANHO_MAXIMO)]],
  });
  protected readonly enviando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly erroDe = mensagemDeErro;
  protected readonly senhaMinima = SENHA_TAMANHO_MINIMO;

  protected cadastrar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);
    this.api.cadastrar(this.formulario.getRawValue()).subscribe({
      next: () => {
        this.notificacoes.sucesso('Conta criada. Entre com seu email e senha.');
        void this.roteador.navigateByUrl('/login');
      },
      error: (erro: ErroApi) => {
        aplicarErrosDoServidor(this.formulario, erro);
        this.erro.set(Object.keys(erro.campos).length === 0 ? erro.message : null);
        this.enviando.set(false);
      },
    });
  }
}
