export type StatusChamado = 'ABERTO' | 'EM_ATENDIMENTO' | 'RESOLVIDO' | 'FECHADO';
export type Urgencia = 'CRITICA' | 'ALTA' | 'MEDIA' | 'BAIXA';
export type CategoriaChamado = 'INCIDENTE' | 'SOLICITACAO' | 'DUVIDA' | 'OUTROS';

export type OrigemClassificacao = 'INFORMADA' | 'IA' | 'AGUARDANDO_MANUAL' | 'MANUAL';

export const ROTULO_ORIGEM: Record<OrigemClassificacao, string> = {
  INFORMADA: 'Informada por quem abriu',
  IA: 'Sugerida pela IA',
  AGUARDANDO_MANUAL: 'Aguardando classificação manual',
  MANUAL: 'Definida por um atendente',
};

export const ROTULO_STATUS: Record<StatusChamado, string> = {
  ABERTO: 'Aberto',
  EM_ATENDIMENTO: 'Em atendimento',
  RESOLVIDO: 'Resolvido',
  FECHADO: 'Fechado',
};

export const ROTULO_URGENCIA: Record<Urgencia, string> = {
  CRITICA: 'Crítica',
  ALTA: 'Alta',
  MEDIA: 'Média',
  BAIXA: 'Baixa',
};

export const ROTULO_CATEGORIA: Record<CategoriaChamado, string> = {
  INCIDENTE: 'Incidente',
  SOLICITACAO: 'Solicitação',
  DUVIDA: 'Dúvida',
  OUTROS: 'Outros',
};

/** Limites iguais aos do backend (Chamado.TITULO_TAMANHO_MAXIMO e DESCRICAO_TAMANHO_MAXIMO). */
export const TITULO_TAMANHO_MAXIMO = 120;
export const DESCRICAO_TAMANHO_MAXIMO = 4000;

export interface AcaoDeStatus {
  destino: StatusChamado;
  rotulo: string;
}

/**
 * Espelha as transições do domínio no backend (StatusChamado). Serve só para decidir quais botões mostrar;
 * se divergir, o servidor recusa com 409 e a tela exibe o motivo.
 */
export const TRANSICOES: Record<StatusChamado, readonly AcaoDeStatus[]> = {
  ABERTO: [{ destino: 'EM_ATENDIMENTO', rotulo: 'Iniciar atendimento' }],
  EM_ATENDIMENTO: [{ destino: 'RESOLVIDO', rotulo: 'Marcar como resolvido' }],
  RESOLVIDO: [
    { destino: 'FECHADO', rotulo: 'Fechar chamado' },
    { destino: 'EM_ATENDIMENTO', rotulo: 'Reabrir atendimento' },
  ],
  FECHADO: [],
};

export function opcoes<K extends string>(rotulos: Record<K, string>): { valor: K; rotulo: string }[] {
  return (Object.keys(rotulos) as K[]).map((valor) => ({ valor, rotulo: rotulos[valor] }));
}

export interface ChamadoResumo {
  id: number;
  titulo: string;
  categoria: CategoriaChamado;
  urgencia: Urgencia;
  origemClassificacao: OrigemClassificacao;
  status: StatusChamado;
  criadoEm: string;
  prazoAtendimento: string;
}

export interface HistoricoStatus {
  statusAnterior: StatusChamado;
  statusNovo: StatusChamado;
  alteradoEm: string;
}

export interface Chamado extends ChamadoResumo {
  descricao: string;
  solicitanteId: number;
  atualizadoEm: string;
  historico: HistoricoStatus[];
  resumo: string | null;
  resumidoEm: string | null;
}

/** Categoria e urgência são opcionais: o que faltar, a IA completa no servidor. */
export interface NovoChamado {
  titulo: string;
  descricao: string;
  categoria?: CategoriaChamado;
  urgencia?: Urgencia;
}

export interface CorrecaoDeClassificacao {
  categoria: CategoriaChamado;
  urgencia: Urgencia;
}

export interface Pagina<T> {
  conteudo: T[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface FiltroDeChamados {
  status?: StatusChamado;
  page: number;
  size: number;
}
