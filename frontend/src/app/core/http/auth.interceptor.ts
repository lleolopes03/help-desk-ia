import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { SessaoService } from '../auth/sessao.service';

const PREFIXO_AUTH = '/auth/';

/** Anexa o token às chamadas protegidas. Login e cadastro não o levam. */
export const authInterceptor: HttpInterceptorFn = (requisicao, proximo) => {
  if (requisicao.url.startsWith(PREFIXO_AUTH)) {
    return proximo(requisicao);
  }
  const token = inject(SessaoService).tokenValido();
  if (token === null) {
    return proximo(requisicao);
  }
  return proximo(requisicao.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};
