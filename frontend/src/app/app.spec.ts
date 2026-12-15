import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { logarComo } from './testing/ajudantes';
import { App } from './app';

describe('App', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  async function renderizar(): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('esconde o menu e o botão Sair quando não há sessão', async () => {
    const tela = await renderizar();

    expect(tela.querySelector('nav')).toBeNull();
    expect(tela.textContent).not.toContain('Sair');
  });

  it('cliente vê o menu sem o link de usuários', async () => {
    logarComo('CLIENTE');

    const tela = await renderizar();

    expect(tela.textContent).toContain('Novo chamado');
    expect(tela.textContent).toContain('Cliente');
    expect(tela.textContent).not.toContain('Novo usuário');
  });

  it('admin vê o link para criar usuários', async () => {
    logarComo('ADMIN');

    const tela = await renderizar();

    expect(tela.textContent).toContain('Novo usuário');
    expect(tela.textContent).toContain('Administrador');
  });
});
