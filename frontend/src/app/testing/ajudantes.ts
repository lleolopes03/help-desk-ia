import { Chamado, ChamadoResumo, Pagina } from '../features/chamados/chamado.model';

/** Monta um JWT só com o que a aplicação lê. A assinatura é falsa: o cliente não a valida. */
export function criarJwt(dados: { sub?: string; perfil?: string; exp?: number } = {}): string {
  const codificar = (objeto: object) =>
    btoa(JSON.stringify(objeto)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  const payload = {
    sub: dados.sub ?? '7',
    perfil: dados.perfil ?? 'CLIENTE',
    exp: dados.exp ?? segundosDaquiA(3600),
  };
  return `${codificar({ alg: 'HS256', typ: 'JWT' })}.${codificar(payload)}.assinatura-falsa`;
}

export function segundosDaquiA(segundos: number): number {
  return Math.floor(Date.now() / 1000) + segundos;
}

/** Grava uma sessão válida no sessionStorage, como se o login já tivesse acontecido. */
export function logarComo(perfil: 'CLIENTE' | 'ATENDENTE' | 'ADMIN', usuarioId = 7): void {
  const token = criarJwt({ sub: String(usuarioId), perfil });
  sessionStorage.setItem(
    'helpdesk.sessao',
    JSON.stringify({ token, perfil, usuarioId, expiraEm: (segundosDaquiA(3600)) * 1000 }),
  );
}

export function preencher(campo: HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement, valor: string): void {
  campo.value = valor;
  campo.dispatchEvent(new Event(campo instanceof HTMLSelectElement ? 'change' : 'input'));
}

export function resumo(sobrescrever: Partial<ChamadoResumo> = {}): ChamadoResumo {
  return {
    id: 1,
    titulo: 'Impressora parada',
    categoria: 'INCIDENTE',
    urgencia: 'ALTA',
    origemClassificacao: 'INFORMADA',
    status: 'ABERTO',
    criadoEm: '2026-01-10T09:00:00Z',
    prazoAtendimento: '2026-01-10T17:00:00Z',
    ...sobrescrever,
  };
}

export function chamado(sobrescrever: Partial<Chamado> = {}): Chamado {
  return {
    ...resumo(),
    descricao: 'Não liga desde segunda.',
    solicitanteId: 7,
    atualizadoEm: '2026-01-10T09:00:00Z',
    historico: [],
    resumo: null,
    resumidoEm: null,
    ...sobrescrever,
  };
}

export function pagina<T>(conteudo: T[], extras: Partial<Pagina<T>> = {}): Pagina<T> {
  return { conteudo, pagina: 0, tamanho: 10, totalElementos: conteudo.length, totalPaginas: 1, ...extras };
}
