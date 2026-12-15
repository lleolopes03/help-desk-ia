import { Perfil } from './sessao';

export interface PayloadJwt {
  usuarioId: number;
  perfil: Perfil;
  /** Em milissegundos desde a época (o JWT guarda em segundos). */
  expiraEm: number;
}

const PERFIS_VALIDOS: readonly string[] = ['CLIENTE', 'ATENDENTE', 'ADMIN'];
const MILISSEGUNDOS_POR_SEGUNDO = 1000;

/**
 * Lê o payload do token só para a interface (mostrar o perfil, esconder botões).
 * Não valida a assinatura: quem autoriza de verdade é sempre o servidor.
 */
export function decodificarJwt(token: string): PayloadJwt | null {
  const partes = token.split('.');
  if (partes.length !== 3) {
    return null;
  }
  try {
    const base64 = partes[1].replace(/-/g, '+').replace(/_/g, '/');
    const bytes = Uint8Array.from(atob(base64), (caractere) => caractere.charCodeAt(0));
    const payload: unknown = JSON.parse(new TextDecoder().decode(bytes));
    return extrairCampos(payload);
  } catch {
    return null;
  }
}

function extrairCampos(payload: unknown): PayloadJwt | null {
  if (typeof payload !== 'object' || payload === null) {
    return null;
  }
  const { sub, perfil, exp } = payload as Record<string, unknown>;
  const usuarioId = Number(sub);
  if (!Number.isInteger(usuarioId) || typeof exp !== 'number') {
    return null;
  }
  if (typeof perfil !== 'string' || !PERFIS_VALIDOS.includes(perfil)) {
    return null;
  }
  return { usuarioId, perfil: perfil as Perfil, expiraEm: exp * MILISSEGUNDOS_POR_SEGUNDO };
}
