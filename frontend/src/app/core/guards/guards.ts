import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Perfil } from '../auth/sessao';
import { SessaoService } from '../auth/sessao.service';
import { NotificacaoService } from '../notificacao/notificacao.service';

const ROTA_DE_LOGIN = '/login';
const ROTA_INICIAL = '/chamados';

/** Exige login; sem ele, manda para /login lembrando para onde a pessoa queria ir. */
export const autenticadoGuard: CanActivateFn = (_rota, estado) => {
  const sessao = inject(SessaoService);
  const roteador = inject(Router);
  if (sessao.estaAutenticado()) {
    return true;
  }
  sessao.sair(); // descarta uma sessão que já expirou
  return roteador.createUrlTree([ROTA_DE_LOGIN], { queryParams: { returnUrl: estado.url } });
};

/** Para telas de entrada (login, cadastro): quem já está logado não precisa delas. */
export const visitanteGuard: CanActivateFn = () => {
  const sessao = inject(SessaoService);
  return sessao.estaAutenticado() ? inject(Router).createUrlTree([ROTA_INICIAL]) : true;
};

/** Exige um dos perfis informados. A interface só esconde; o servidor continua sendo quem decide. */
export const perfilGuard =
  (...perfisPermitidos: Perfil[]): CanActivateFn =>
  (_rota, estado) => {
    const sessao = inject(SessaoService);
    const roteador = inject(Router);
    if (!sessao.estaAutenticado()) {
      sessao.sair();
      return roteador.createUrlTree([ROTA_DE_LOGIN], { queryParams: { returnUrl: estado.url } });
    }
    const perfil = sessao.perfil();
    if (perfil !== null && perfisPermitidos.includes(perfil)) {
      return true;
    }
    inject(NotificacaoService).erro('Você não tem permissão para acessar esta página.');
    return roteador.createUrlTree([ROTA_INICIAL]);
  };
