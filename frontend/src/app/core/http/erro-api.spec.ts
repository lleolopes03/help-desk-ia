import { HttpErrorResponse } from '@angular/common/http';
import { ErroApi } from './erro-api';

describe('ErroApi', () => {
  it('lê título, detalhe e erros por campo de um ProblemDetail', () => {
    const http = new HttpErrorResponse({
      status: 400,
      error: { title: 'Dados inválidos', detail: 'Um ou mais campos são inválidos.', erros: { titulo: 'não deve estar em branco' } },
    });

    const erro = ErroApi.deHttp(http);

    expect(erro.status).toBe(400);
    expect(erro.titulo).toBe('Dados inválidos');
    expect(erro.message).toBe('Um ou mais campos são inválidos.');
    expect(erro.campos).toEqual({ titulo: 'não deve estar em branco' });
  });

  it('explica a falta de conexão (status 0)', () => {
    const erro = ErroApi.deHttp(new HttpErrorResponse({ status: 0 }));

    expect(erro.status).toBe(0);
    expect(erro.message).toContain('conectar ao servidor');
  });

  it('usa uma mensagem padrão quando o corpo não é um ProblemDetail', () => {
    const erro = ErroApi.deHttp(new HttpErrorResponse({ status: 502, error: '<html>Bad Gateway</html>' }));

    expect(erro.message).toBe('Não foi possível concluir a operação.');
    expect(erro.campos).toEqual({});
  });
});
