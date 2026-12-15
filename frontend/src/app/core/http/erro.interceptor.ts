import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { SessaoService } from '../auth/sessao.service';
import { NotificacaoService } from '../notificacao/notificacao.service';
import { ErroApi } from './erro-api';

const PREFIXO_AUTH = '/auth/';
const STATUS_NAO_AUTENTICADO = 401;
const STATUS_SEM_PERMISSAO = 403;
const STATUS_ERRO_DO_SERVIDOR = 500;
const MENSAGEM_SESSAO_EXPIRADA = 'Sua sessão expirou. Entre novamente.';

/**
 * Trata o que é transversal: sessão expirada, falta de permissão e falha de servidor ou de rede.
 * Os demais erros (400, 404, 409) seguem para a tela, que sabe onde mostrá-los.
 */
export const erroInterceptor: HttpInterceptorFn = (requisicao, proximo) => {
  const sessao = inject(SessaoService);
  const roteador = inject(Router);
  const notificacoes = inject(NotificacaoService);

  return proximo(requisicao).pipe(
    catchError((falha: unknown) => {
      if (!(falha instanceof HttpErrorResponse)) {
        return throwError(() => falha);
      }
      const erro = ErroApi.deHttp(falha);
      // Um 401 em /auth/login é "senha errada", não "sessão expirada".
      const sessaoExpirou = erro.status === STATUS_NAO_AUTENTICADO && !requisicao.url.startsWith(PREFIXO_AUTH);

      if (sessaoExpirou) {
        const destino = roteador.url;
        sessao.sair();
        notificacoes.erro(MENSAGEM_SESSAO_EXPIRADA);
        void roteador.navigate(['/login'], { queryParams: { returnUrl: destino } });
      } else if (erro.status === STATUS_SEM_PERMISSAO || erro.status === 0 || erro.status >= STATUS_ERRO_DO_SERVIDOR) {
        notificacoes.erro(erro.message);
      }
      return throwError(() => erro);
    }),
  );
};
