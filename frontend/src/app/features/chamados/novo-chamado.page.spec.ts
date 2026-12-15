import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { erroInterceptor } from '../../core/http/erro.interceptor';
import { vi } from 'vitest';
import { chamado, preencher } from '../../testing/ajudantes';
import { NotificacaoService } from '../../core/notificacao/notificacao.service';
import { NovoChamadoPage } from './novo-chamado.page';

describe('NovoChamadoPage', () => {
  let fixture: ComponentFixture<NovoChamadoPage>;
  let controle: HttpTestingController;
  let roteador: Router;

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([erroInterceptor])), provideHttpClientTesting()] });
    roteador = TestBed.inject(Router);
    vi.spyOn(roteador, 'navigate').mockResolvedValue(true);
    controle = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(NovoChamadoPage);
    await fixture.whenStable();
  });

  afterEach(() => controle.verify());

  const el = () => fixture.nativeElement as HTMLElement;

  async function enviar(titulo: string, descricao: string): Promise<void> {
    preencher(el().querySelector<HTMLInputElement>('#titulo')!, titulo);
    preencher(el().querySelector<HTMLTextAreaElement>('#descricao')!, descricao);
    el().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  }

  it('não envia com título e descrição vazios', async () => {
    await enviar('', '');

    controle.expectNone('/chamados');
    expect(el().querySelectorAll('.erro-campo').length).toBeGreaterThanOrEqual(2);
  });

  it('recusa título maior que o limite', async () => {
    await enviar('a'.repeat(121), 'descrição');

    controle.expectNone('/chamados');
    expect(el().textContent).toContain('no máximo 120 caracteres');
  });

  it('sem escolher categoria e urgência, não as envia: a IA classifica no servidor', async () => {
    await enviar('Sem rede', 'Sala 3 sem internet');

    const requisicao = controle.expectOne('/chamados');
    expect(requisicao.request.body).toEqual({ titulo: 'Sem rede', descricao: 'Sala 3 sem internet' });
    requisicao.flush(chamado({ id: 42 }));
    await fixture.whenStable();

    expect(roteador.navigate).toHaveBeenCalledWith(['/chamados', 42]);
    expect(TestBed.inject(NotificacaoService).notificacoes()[0].texto).toContain('#42');
  });

  it('envia categoria e urgência quando a pessoa escolhe', async () => {
    preencher(el().querySelector<HTMLSelectElement>('#categoria')!, 'DUVIDA');
    preencher(el().querySelector<HTMLSelectElement>('#urgencia')!, 'BAIXA');
    await enviar('Como imprimir', 'Preciso de ajuda');

    const requisicao = controle.expectOne('/chamados');
    expect(requisicao.request.body).toEqual({
      titulo: 'Como imprimir',
      descricao: 'Preciso de ajuda',
      categoria: 'DUVIDA',
      urgencia: 'BAIXA',
    });
    requisicao.flush(chamado({ id: 42 }));
    await fixture.whenStable();

    expect(roteador.navigate).toHaveBeenCalledWith(['/chamados', 42]);
    expect(TestBed.inject(NotificacaoService).notificacoes()[0].texto).toContain('#42');
  });

  it('mostra no campo o erro de validação devolvido pelo servidor', async () => {
    await enviar('Sem rede', 'descrição');

    controle.expectOne('/chamados').flush(
      { title: 'Dados inválidos', erros: { titulo: 'não deve estar em branco' } },
      { status: 400, statusText: 'Bad Request' },
    );
    await fixture.whenStable();

    expect(el().textContent).toContain('não deve estar em branco');
    expect(roteador.navigate).not.toHaveBeenCalled();
  });
});
