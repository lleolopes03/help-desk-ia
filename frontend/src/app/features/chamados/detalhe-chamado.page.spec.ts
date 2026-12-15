import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { erroInterceptor } from '../../core/http/erro.interceptor';
import { provideRouter } from '@angular/router';
import { chamado, logarComo } from '../../testing/ajudantes';
import { Chamado } from './chamado.model';
import { DetalheChamadoPage } from './detalhe-chamado.page';

describe('DetalheChamadoPage', () => {
  let fixture: ComponentFixture<DetalheChamadoPage>;
  let controle: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
  });

  afterEach(() => controle.verify());

  const el = () => fixture.nativeElement as HTMLElement;
  const botoes = () => Array.from(el().querySelectorAll<HTMLButtonElement>('section[aria-label="Ações de atendimento"] button'));

  async function abrir(perfil: 'CLIENTE' | 'ATENDENTE' | 'ADMIN', dados: Chamado): Promise<void> {
    logarComo(perfil);
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([erroInterceptor])), provideHttpClientTesting()] });
    controle = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(DetalheChamadoPage);
    fixture.componentRef.setInput('id', String(dados.id));
    fixture.detectChanges();
    controle.expectOne(`/chamados/${dados.id}`).flush(dados);
    await fixture.whenStable();
  }

  it('mostra os dados e o histórico do chamado', async () => {
    await abrir(
      'CLIENTE',
      chamado({
        id: 5,
        titulo: 'Sem rede',
        status: 'EM_ATENDIMENTO',
        historico: [{ statusAnterior: 'ABERTO', statusNovo: 'EM_ATENDIMENTO', alteradoEm: '2026-01-10T10:00:00Z' }],
      }),
    );

    expect(el().textContent).toContain('#5 · Sem rede');
    expect(el().textContent).toContain('Não liga desde segunda.');
    expect(el().querySelectorAll('.historico li')).toHaveLength(1);
    expect(el().querySelector('.historico')!.textContent).toContain('Aberto → Em atendimento');
  });

  it('cliente não vê os botões de mudança de status', async () => {
    await abrir('CLIENTE', chamado({ id: 5, status: 'ABERTO' }));

    expect(botoes()).toHaveLength(0);
  });

  it.each([
    ['ABERTO', ['Iniciar atendimento']],
    ['EM_ATENDIMENTO', ['Marcar como resolvido']],
    ['RESOLVIDO', ['Fechar chamado', 'Reabrir atendimento']],
    ['FECHADO', []],
  ] as const)('atendente vê as ações de %s', async (status, esperados) => {
    await abrir('ATENDENTE', chamado({ id: 5, status }));

    expect(botoes().map((b) => b.textContent!.trim())).toEqual([...esperados]);
  });

  it('admin também vê as ações', async () => {
    await abrir('ADMIN', chamado({ id: 5, status: 'ABERTO' }));

    expect(botoes()).toHaveLength(1);
  });

  it('muda o status e atualiza a tela com a resposta do servidor', async () => {
    await abrir('ATENDENTE', chamado({ id: 5, status: 'ABERTO' }));

    botoes()[0].click();
    const requisicao = controle.expectOne('/chamados/5/status');
    expect(requisicao.request.method).toBe('PATCH');
    expect(requisicao.request.body).toEqual({ status: 'EM_ATENDIMENTO' });
    requisicao.flush(
      chamado({
        id: 5,
        status: 'EM_ATENDIMENTO',
        historico: [{ statusAnterior: 'ABERTO', statusNovo: 'EM_ATENDIMENTO', alteradoEm: '2026-01-10T10:00:00Z' }],
      }),
    );
    await fixture.whenStable();

    expect(botoes().map((b) => b.textContent!.trim())).toEqual(['Marcar como resolvido']);
    expect(el().querySelectorAll('.historico li')).toHaveLength(1);
  });

  it('mostra o motivo quando o servidor recusa a transição (409)', async () => {
    await abrir('ATENDENTE', chamado({ id: 5, status: 'ABERTO' }));

    botoes()[0].click();
    controle.expectOne('/chamados/5/status').flush(
      { title: 'Transição de status inválida', detail: 'Transição de status não permitida: ABERTO -> EM_ATENDIMENTO' },
      { status: 409, statusText: 'Conflict' },
    );
    await fixture.whenStable();

    expect(el().querySelector('[role="alert"]')?.textContent).toContain('Transição de status não permitida');
    expect(botoes().every((b) => !b.disabled)).toBe(true);
  });

  it('mostra erro quando o chamado não existe', async () => {
    logarComo('CLIENTE');
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([erroInterceptor])), provideHttpClientTesting()] });
    controle = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(DetalheChamadoPage);
    fixture.componentRef.setInput('id', '999');
    fixture.detectChanges();

    controle.expectOne('/chamados/999').flush({ detail: 'Chamado 999 não encontrado' }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();

    expect(el().querySelector('[role="alert"]')?.textContent).toContain('Chamado 999 não encontrado');
  });
});
