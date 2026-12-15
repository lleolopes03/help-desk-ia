import { HttpErrorResponse } from '@angular/common/http';

const MENSAGEM_SEM_CONEXAO = 'Não foi possível conectar ao servidor. Verifique sua conexão.';
const MENSAGEM_PADRAO = 'Não foi possível concluir a operação.';

interface ProblemDetail {
  title?: string;
  detail?: string;
  erros?: Record<string, string>;
}

/** O ProblemDetail do backend em forma simples, para as telas não lidarem com HttpErrorResponse. */
export class ErroApi extends Error {
  constructor(
    readonly status: number,
    readonly titulo: string | null,
    readonly detalhe: string | null,
    readonly campos: Record<string, string>,
  ) {
    super(detalhe ?? titulo ?? MENSAGEM_PADRAO);
  }

  static deHttp(erro: HttpErrorResponse): ErroApi {
    if (erro.status === 0) {
      return new ErroApi(0, null, MENSAGEM_SEM_CONEXAO, {});
    }
    const corpo = (typeof erro.error === 'object' && erro.error !== null ? erro.error : {}) as ProblemDetail;
    return new ErroApi(erro.status, corpo.title ?? null, corpo.detail ?? null, corpo.erros ?? {});
  }
}
