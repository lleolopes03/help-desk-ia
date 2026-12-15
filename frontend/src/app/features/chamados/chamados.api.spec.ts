import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { chamado, pagina, resumo } from '../../testing/ajudantes';
import { ChamadosApi } from './chamados.api';

describe('ChamadosApi', () => {
  let api: ChamadosApi;
  let controle: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(ChamadosApi);
    controle = TestBed.inject(HttpTestingController);
  });

  afterEach(() => controle.verify());

  it('lista com página, tamanho e filtro de status', () => {
    let recebida: unknown;
    api.listar({ status: 'ABERTO', page: 2, size: 10 }).subscribe((p) => (recebida = p));

    const requisicao = controle.expectOne((r) => r.url === '/chamados');
    expect(requisicao.request.method).toBe('GET');
    expect(requisicao.request.params.get('page')).toBe('2');
    expect(requisicao.request.params.get('size')).toBe('10');
    expect(requisicao.request.params.get('status')).toBe('ABERTO');
    requisicao.flush(pagina([resumo()]));
    expect(recebida).toEqual(pagina([resumo()]));
  });

  it('não envia o parâmetro status quando não há filtro', () => {
    api.listar({ page: 0, size: 10 }).subscribe();

    const requisicao = controle.expectOne((r) => r.url === '/chamados');
    expect(requisicao.request.params.has('status')).toBe(false);
    requisicao.flush(pagina([]));
  });

  it('detalha pelo id', () => {
    api.detalhar(5).subscribe();

    const requisicao = controle.expectOne('/chamados/5');
    expect(requisicao.request.method).toBe('GET');
    requisicao.flush(chamado({ id: 5 }));
  });

  it('abre um chamado com POST', () => {
    const novo = { titulo: 'Sem rede', descricao: 'Sala 3', categoria: 'INCIDENTE', urgencia: 'ALTA' } as const;

    api.abrir(novo).subscribe();

    const requisicao = controle.expectOne('/chamados');
    expect(requisicao.request.method).toBe('POST');
    expect(requisicao.request.body).toEqual(novo);
    requisicao.flush(chamado());
  });

  it('muda o status com PATCH e o destino no corpo', () => {
    api.mudarStatus(5, 'EM_ATENDIMENTO').subscribe();

    const requisicao = controle.expectOne('/chamados/5/status');
    expect(requisicao.request.method).toBe('PATCH');
    expect(requisicao.request.body).toEqual({ status: 'EM_ATENDIMENTO' });
    requisicao.flush(chamado());
  });
});
