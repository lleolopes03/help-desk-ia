import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, TestRequest, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { erroInterceptor } from '../../core/http/erro.interceptor';
import { provideRouter } from '@angular/router';
import { pagina, resumo } from '../../testing/ajudantes';
import { ListaChamadosPage } from './lista-chamados.page';

describe('ListaChamadosPage', () => {
  let fixture: ComponentFixture<ListaChamadosPage>;
  let controle: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([erroInterceptor])), provideHttpClientTesting()] });
    controle = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ListaChamadosPage);
    fixture.detectChanges();
  });

  afterEach(() => controle.verify());

  const el = () => fixture.nativeElement as HTMLElement;
  const lista = (): TestRequest => controle.expectOne((r) => r.url === '/chamados');

  it('mostra os chamados com status e link para o detalhe', async () => {
    lista().flush(pagina([resumo({ id: 3, titulo: 'Sem rede', status: 'EM_ATENDIMENTO' })]));
    await fixture.whenStable();

    expect(el().querySelectorAll('tbody tr')).toHaveLength(1);
    expect(el().textContent).toContain('Sem rede');
    expect(el().textContent).toContain('Em atendimento');
    expect(el().querySelector('tbody a')!.getAttribute('href')).toBe('/chamados/3');
  });

  it('mostra mensagem quando não há chamados', async () => {
    lista().flush(pagina([]));
    await fixture.whenStable();

    expect(el().textContent).toContain('Nenhum chamado encontrado.');
  });

  it('refaz a consulta com o status escolhido e volta à primeira página', async () => {
    lista().flush(pagina([resumo()], { totalPaginas: 3 }));
    await fixture.whenStable();

    const seletor = el().querySelector<HTMLSelectElement>('#filtro-status')!;
    seletor.value = 'RESOLVIDO';
    seletor.dispatchEvent(new Event('change'));

    const requisicao = lista();
    expect(requisicao.request.params.get('status')).toBe('RESOLVIDO');
    expect(requisicao.request.params.get('page')).toBe('0');
    requisicao.flush(pagina([]));
  });

  it('pagina para a frente e para trás', async () => {
    lista().flush(pagina([resumo()], { totalPaginas: 2, totalElementos: 12 }));
    await fixture.whenStable();
    const [anterior, proxima] = Array.from(el().querySelectorAll<HTMLButtonElement>('.paginacao button'));
    expect(anterior.disabled).toBe(true);
    expect(proxima.disabled).toBe(false);

    proxima.click();
    const segunda = lista();
    expect(segunda.request.params.get('page')).toBe('1');
    segunda.flush(pagina([resumo({ id: 11 })], { pagina: 1, totalPaginas: 2, totalElementos: 12 }));
    await fixture.whenStable();

    const botoes = Array.from(el().querySelectorAll<HTMLButtonElement>('.paginacao button'));
    expect(botoes[0].disabled).toBe(false);
    expect(botoes[1].disabled).toBe(true);
    expect(el().textContent).toContain('Página 2 de 2');
  });

  it('mostra o erro devolvido pelo servidor', async () => {
    lista().flush({ detail: 'Parâmetro inválido' }, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();

    expect(el().querySelector('[role="alert"]')?.textContent).toContain('Parâmetro inválido');
  });
});
