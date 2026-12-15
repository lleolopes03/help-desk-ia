import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { erroInterceptor } from '../../core/http/erro.interceptor';
import { vi } from 'vitest';
import { preencher } from '../../testing/ajudantes';
import { CadastroPage } from './cadastro.page';

describe('CadastroPage', () => {
  let fixture: ComponentFixture<CadastroPage>;
  let controle: HttpTestingController;
  let roteador: Router;

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([erroInterceptor])), provideHttpClientTesting()] });
    roteador = TestBed.inject(Router);
    vi.spyOn(roteador, 'navigateByUrl').mockResolvedValue(true);
    controle = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(CadastroPage);
    await fixture.whenStable();
  });

  afterEach(() => controle.verify());

  const el = () => fixture.nativeElement as HTMLElement;

  async function enviar(nome: string, email: string, senha: string): Promise<void> {
    preencher(el().querySelector<HTMLInputElement>('#nome')!, nome);
    preencher(el().querySelector<HTMLInputElement>('#email')!, email);
    preencher(el().querySelector<HTMLInputElement>('#senha')!, senha);
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  }

  it('exige senha com ao menos 8 caracteres', async () => {
    await enviar('Maria', 'maria@empresa.com', 'curta');

    controle.expectNone('/auth/cadastro');
    expect(el().textContent).toContain('ao menos 8 caracteres');
  });

  it('cadastra e leva ao login', async () => {
    await enviar('Maria', 'maria@empresa.com', 'senha-segura');

    const requisicao = controle.expectOne('/auth/cadastro');
    expect(requisicao.request.body).toEqual({ nome: 'Maria', email: 'maria@empresa.com', senha: 'senha-segura' });
    requisicao.flush({ id: 1, nome: 'Maria', email: 'maria@empresa.com', perfil: 'CLIENTE' });
    await fixture.whenStable();

    expect(roteador.navigateByUrl).toHaveBeenCalledWith('/login');
  });

  it('mostra o conflito de email já cadastrado', async () => {
    await enviar('Maria', 'maria@empresa.com', 'senha-segura');

    controle.expectOne('/auth/cadastro').flush({ detail: 'Já existe um usuário com este email' }, { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();

    expect(el().querySelector('[role="alert"]')?.textContent).toContain('Já existe um usuário');
    expect(roteador.navigateByUrl).not.toHaveBeenCalled();
  });
});
