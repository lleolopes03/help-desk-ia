import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { erroInterceptor } from '../../core/http/erro.interceptor';
import { vi } from 'vitest';
import { criarJwt, preencher } from '../../testing/ajudantes';
import { LoginPage } from './login.page';

describe('LoginPage', () => {
  let fixture: ComponentFixture<LoginPage>;
  let controle: HttpTestingController;
  let roteador: Router;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([erroInterceptor])), provideHttpClientTesting()] });
    roteador = TestBed.inject(Router);
    vi.spyOn(roteador, 'navigateByUrl').mockResolvedValue(true);
    controle = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(LoginPage);
    await fixture.whenStable();
  });

  afterEach(() => controle.verify());

  const el = () => fixture.nativeElement as HTMLElement;
  const campo = (id: string) => el().querySelector<HTMLInputElement>(`#${id}`)!;

  async function enviar(email: string, senha: string): Promise<void> {
    preencher(campo('email'), email);
    preencher(campo('senha'), senha);
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  }

  it('não chama o servidor com o formulário vazio e mostra os erros', async () => {
    await enviar('', '');

    controle.expectNone('/auth/login');
    expect(el().textContent).toContain('Campo obrigatório.');
  });

  it('recusa email mal formado', async () => {
    await enviar('isto-nao-e-email', 'senha-segura');

    controle.expectNone('/auth/login');
    expect(el().textContent).toContain('email válido');
  });

  it('entra e vai para a lista de chamados', async () => {
    await enviar('maria@empresa.com', 'senha-segura');

    controle.expectOne('/auth/login').flush({ token: criarJwt(), tipo: 'Bearer', expiraEm: '' });
    await fixture.whenStable();

    expect(roteador.navigateByUrl).toHaveBeenCalledWith('/chamados');
  });

  it('volta para a rota pretendida quando o returnUrl é interno', async () => {
    fixture.componentRef.setInput('returnUrl', '/chamados/5');

    await enviar('maria@empresa.com', 'senha-segura');
    controle.expectOne('/auth/login').flush({ token: criarJwt(), tipo: 'Bearer', expiraEm: '' });
    await fixture.whenStable();

    expect(roteador.navigateByUrl).toHaveBeenCalledWith('/chamados/5');
  });

  it('ignora returnUrl que aponta para outro site', async () => {
    fixture.componentRef.setInput('returnUrl', 'https://site-malicioso.com');

    await enviar('maria@empresa.com', 'senha-segura');
    controle.expectOne('/auth/login').flush({ token: criarJwt(), tipo: 'Bearer', expiraEm: '' });
    await fixture.whenStable();

    expect(roteador.navigateByUrl).toHaveBeenCalledWith('/chamados');
  });

  it('mostra a mensagem do servidor quando as credenciais estão erradas', async () => {
    await enviar('maria@empresa.com', 'senha-errada');

    controle.expectOne('/auth/login').flush({ detail: 'Email ou senha inválidos' }, { status: 401, statusText: 'Unauthorized' });
    await fixture.whenStable();

    expect(el().querySelector('[role="alert"]')?.textContent).toContain('Email ou senha inválidos');
    expect(roteador.navigateByUrl).not.toHaveBeenCalled();
    expect(campo('senha').closest('form')!.querySelector('button')!.disabled).toBe(false);
  });
});
