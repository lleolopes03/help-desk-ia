import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { criarJwt, logarComo, segundosDaquiA } from '../../testing/ajudantes';
import { SessaoService } from './sessao.service';

describe('SessaoService', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
  });

  afterEach(() => {
    TestBed.inject(HttpTestingController).verify();
  });

  it('entrar guarda a sessão com o perfil lido do token', () => {
    const sessao = TestBed.inject(SessaoService);
    const token = criarJwt({ sub: '9', perfil: 'ATENDENTE' });

    sessao.entrar('joana@empresa.com', 'senha-segura').subscribe();
    const requisicao = TestBed.inject(HttpTestingController).expectOne('/auth/login');
    expect(requisicao.request.body).toEqual({ email: 'joana@empresa.com', senha: 'senha-segura' });
    requisicao.flush({ token, tipo: 'Bearer', expiraEm: '2030-01-01T00:00:00Z' });

    expect(sessao.estaAutenticado()).toBe(true);
    expect(sessao.perfil()).toBe('ATENDENTE');
    expect(sessao.atendeChamados()).toBe(true);
    expect(sessao.tokenValido()).toBe(token);
    expect(sessionStorage.getItem('helpdesk.sessao')).toContain(token);
  });

  it('cliente não é marcado como quem atende chamados', () => {
    logarComo('CLIENTE');

    expect(TestBed.inject(SessaoService).atendeChamados()).toBe(false);
  });

  it('restaura a sessão do sessionStorage (como após um F5)', () => {
    logarComo('ADMIN', 3);

    const sessao = TestBed.inject(SessaoService);

    expect(sessao.estaAutenticado()).toBe(true);
    expect(sessao.sessao()?.usuarioId).toBe(3);
  });

  it('sair limpa o estado e o storage', () => {
    logarComo('CLIENTE');
    const sessao = TestBed.inject(SessaoService);

    sessao.sair();

    expect(sessao.estaAutenticado()).toBe(false);
    expect(sessao.tokenValido()).toBeNull();
    expect(sessionStorage.getItem('helpdesk.sessao')).toBeNull();
  });

  it('trata sessão expirada como não autenticada e não entrega o token', () => {
    sessionStorage.setItem(
      'helpdesk.sessao',
      JSON.stringify({ token: 'x', perfil: 'CLIENTE', usuarioId: 1, expiraEm: Date.now() - 1000 }),
    );

    const sessao = TestBed.inject(SessaoService);

    expect(sessao.estaAutenticado()).toBe(false);
    expect(sessao.tokenValido()).toBeNull();
  });

  it('falha se o servidor devolver um token ilegível, sem criar sessão', () => {
    const sessao = TestBed.inject(SessaoService);
    let falhou = false;

    sessao.entrar('a@b.com', 'senha-segura').subscribe({ error: () => (falhou = true) });
    TestBed.inject(HttpTestingController).expectOne('/auth/login').flush({ token: 'lixo', tipo: 'Bearer', expiraEm: '' });

    expect(falhou).toBe(true);
    expect(sessao.estaAutenticado()).toBe(false);
  });

  it('ignora storage corrompido', () => {
    sessionStorage.setItem('helpdesk.sessao', '{nao-e-json');

    expect(TestBed.inject(SessaoService).estaAutenticado()).toBe(false);
    expect(sessionStorage.getItem('helpdesk.sessao')).toBeNull();
  });

  it('o token de teste expira conforme o exp informado', () => {
    expect(segundosDaquiA(10)).toBeGreaterThan(Math.floor(Date.now() / 1000));
  });
});
