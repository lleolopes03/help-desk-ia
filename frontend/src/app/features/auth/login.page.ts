import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { urlInternaSegura } from '../../core/auth/url-segura';
import { SessaoService } from '../../core/auth/sessao.service';
import { ErroApi } from '../../core/http/erro-api';
import { mensagemDeErro } from '../../shared/mensagens-validacao';

const DESTINO_PADRAO = '/chamados';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.page.html',
})
export class LoginPage {
  private readonly sessao = inject(SessaoService);
  private readonly roteador = inject(Router);

  /** Vem da query string (?returnUrl=) pelo binding de rota. */
  readonly returnUrl = input<string>();

  protected readonly formulario = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required]],
  });
  protected readonly enviando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly erroDe = mensagemDeErro;

  protected entrar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);
    const { email, senha } = this.formulario.getRawValue();
    this.sessao.entrar(email, senha).subscribe({
      next: () => void this.roteador.navigateByUrl(urlInternaSegura(this.returnUrl()) ?? DESTINO_PADRAO),
      error: (erro: ErroApi) => {
        this.erro.set(erro.message);
        this.enviando.set(false);
      },
    });
  }
}
