import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { logarComo } from '../../testing/ajudantes';
import { SessaoService } from '../auth/sessao.service';
import { NotificacaoService } from '../notificacao/notificacao.service';
import { ErroApi } from './erro-api';
import { erroInterceptor } from './erro.interceptor';

describe('erroInterceptor', () => {
  let http: HttpClient;
  let controle: HttpTestingController;
  let roteador: Router;
  let notificacoes: NotificacaoService;

  beforeEach(() => {
    sessionStorage.clear();
    logarComo('CLIENTE');
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(withInterceptors([erroInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpClient);
    controle = TestBed.inject(HttpTestingController);
    roteador = TestBed.inject(Router);
    notificacoes = TestBed.inject(NotificacaoService);
    vi.spyOn(roteador, 'navigate').mockResolvedValue(true);
  });

  afterEach(() => controle.verify());

  function falhar(url: string, status: number, corpo: object | null = null): ErroApi {
    let recebido!: ErroApi;
    http.get(url).subscribe({ error: (erro: ErroApi) => (recebido = erro) });
    controle.expectOne(url).flush(corpo, { status, statusText: 'erro' });
    return recebido;
  }

  it('401 numa rota protegida encerra a sessão e leva ao login', () => {
    const erro = falhar('/chamados', 401, { title: 'Não autenticado' });

    expect(erro).toBeInstanceOf(ErroApi);
    expect(TestBed.inject(SessaoService).estaAutenticado()).toBe(false);
    expect(roteador.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: expect.any(String) } });
    expect(notificacoes.notificacoes()[0].texto).toContain('sessão expirou');
  });

  it('401 em /auth/login (senha errada) não derruba nada nem redireciona', () => {
    const erro = falhar('/auth/login', 401, { detail: 'Email ou senha inválidos' });

    expect(erro.message).toBe('Email ou senha inválidos');
    expect(roteador.navigate).not.toHaveBeenCalled();
    expect(notificacoes.notificacoes()).toHaveLength(0);
    expect(TestBed.inject(SessaoService).estaAutenticado()).toBe(true);
  });

  it('403 avisa a falta de permissão e mantém a sessão', () => {
    falhar('/chamados/1/status', 403, { detail: 'Você não tem permissão para esta operação.' });

    expect(notificacoes.notificacoes()[0].texto).toContain('não tem permissão');
    expect(TestBed.inject(SessaoService).estaAutenticado()).toBe(true);
  });

  it('erro de servidor e falta de rede viram aviso', () => {
    falhar('/chamados', 500, { title: 'Erro interno', detail: 'Erro interno. Tente novamente mais tarde.' });
    falhar('/chamados', 0);

    expect(notificacoes.notificacoes().map((n) => n.texto)).toEqual([
      'Erro interno. Tente novamente mais tarde.',
      expect.stringContaining('conectar ao servidor'),
    ]);
  });

  it.each([400, 404, 409])('%i segue para a tela, sem aviso global', (status) => {
    const erro = falhar('/chamados/1', status, { title: 'Algo', detail: 'Detalhe' });

    expect(erro.status).toBe(status);
    expect(notificacoes.notificacoes()).toHaveLength(0);
    expect(roteador.navigate).not.toHaveBeenCalled();
  });
});
