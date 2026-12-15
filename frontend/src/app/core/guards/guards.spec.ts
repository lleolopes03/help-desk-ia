import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, CanActivateFn, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { logarComo } from '../../testing/ajudantes';
import { NotificacaoService } from '../notificacao/notificacao.service';
import { autenticadoGuard, perfilGuard, visitanteGuard } from './guards';

describe('guards', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  function executar(guard: CanActivateFn, url = '/chamados/5'): boolean | UrlTree {
    return TestBed.runInInjectionContext(
      () => guard({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot) as boolean | UrlTree,
    );
  }

  function caminho(arvore: boolean | UrlTree): string {
    return TestBed.inject(Router).serializeUrl(arvore as UrlTree);
  }

  describe('autenticadoGuard', () => {
    it('libera quem está logado', () => {
      logarComo('CLIENTE');

      expect(executar(autenticadoGuard)).toBe(true);
    });

    it('manda para o login guardando a rota pretendida', () => {
      expect(caminho(executar(autenticadoGuard, '/chamados/5'))).toBe('/login?returnUrl=%2Fchamados%2F5');
    });

    it('descarta sessão expirada ao barrar', () => {
      sessionStorage.setItem('helpdesk.sessao', JSON.stringify({ token: 'x', perfil: 'CLIENTE', usuarioId: 1, expiraEm: 1 }));

      executar(autenticadoGuard);

      expect(sessionStorage.getItem('helpdesk.sessao')).toBeNull();
    });
  });

  describe('visitanteGuard', () => {
    it('libera quem não está logado', () => {
      expect(executar(visitanteGuard)).toBe(true);
    });

    it('leva quem já está logado para a lista de chamados', () => {
      logarComo('CLIENTE');

      expect(caminho(executar(visitanteGuard))).toBe('/chamados');
    });
  });

  describe('perfilGuard', () => {
    it('libera o perfil permitido', () => {
      logarComo('ADMIN');

      expect(executar(perfilGuard('ADMIN'))).toBe(true);
    });

    it.each(['CLIENTE', 'ATENDENTE'] as const)('barra %s, avisa e volta para a lista', (perfil) => {
      logarComo(perfil);

      const resultado = executar(perfilGuard('ADMIN'), '/usuarios/novo');

      expect(caminho(resultado)).toBe('/chamados');
      expect(TestBed.inject(NotificacaoService).notificacoes()[0].texto).toContain('não tem permissão');
    });

    it('sem login, manda para o login', () => {
      expect(caminho(executar(perfilGuard('ADMIN'), '/usuarios/novo'))).toBe('/login?returnUrl=%2Fusuarios%2Fnovo');
    });

    it('aceita mais de um perfil', () => {
      logarComo('ATENDENTE');

      expect(executar(perfilGuard('ATENDENTE', 'ADMIN'))).toBe(true);
    });
  });
});
