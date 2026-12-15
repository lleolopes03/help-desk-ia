import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { criarJwt, logarComo } from '../../testing/ajudantes';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let controle: HttpTestingController;

  function configurar(): void {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpClient);
    controle = TestBed.inject(HttpTestingController);
  }

  beforeEach(() => sessionStorage.clear());
  afterEach(() => controle.verify());

  it('anexa o token Bearer às chamadas protegidas', () => {
    logarComo('CLIENTE');
    configurar();

    http.get('/chamados').subscribe();

    const requisicao = controle.expectOne('/chamados');
    expect(requisicao.request.headers.get('Authorization')).toMatch(/^Bearer .+\..+\..+$/);
    requisicao.flush({});
  });

  it('não anexa o token em /auth/**', () => {
    logarComo('CLIENTE');
    configurar();

    http.post('/auth/login', {}).subscribe();

    const requisicao = controle.expectOne('/auth/login');
    expect(requisicao.request.headers.has('Authorization')).toBe(false);
    requisicao.flush({});
  });

  it('não anexa nada sem sessão', () => {
    configurar();

    http.get('/chamados').subscribe();

    const requisicao = controle.expectOne('/chamados');
    expect(requisicao.request.headers.has('Authorization')).toBe(false);
    requisicao.flush({});
  });

  it('não envia token expirado', () => {
    sessionStorage.setItem(
      'helpdesk.sessao',
      JSON.stringify({ token: criarJwt(), perfil: 'CLIENTE', usuarioId: 7, expiraEm: Date.now() - 1 }),
    );
    configurar();

    http.get('/chamados').subscribe();

    const requisicao = controle.expectOne('/chamados');
    expect(requisicao.request.headers.has('Authorization')).toBe(false);
    requisicao.flush({});
  });
});
