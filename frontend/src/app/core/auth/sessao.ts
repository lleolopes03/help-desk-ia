export type Perfil = 'CLIENTE' | 'ATENDENTE' | 'ADMIN';

export const ROTULO_PERFIL: Record<Perfil, string> = {
  CLIENTE: 'Cliente',
  ATENDENTE: 'Atendente',
  ADMIN: 'Administrador',
};

/** Perfis que veem todos os chamados e mudam status. Espelha Perfil.atendeChamados() do backend. */
export const PERFIS_QUE_ATENDEM: readonly Perfil[] = ['ATENDENTE', 'ADMIN'];

export interface Sessao {
  token: string;
  perfil: Perfil;
  usuarioId: number;
  /** Instante de expiração em milissegundos desde a época, extraído do próprio token. */
  expiraEm: number;
}

export interface TokenResponse {
  token: string;
  tipo: string;
  expiraEm: string;
}
