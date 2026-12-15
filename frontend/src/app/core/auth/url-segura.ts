/**
 * Aceita só caminhos internos da aplicação como destino pós-login. Sem isso, um link
 * /login?returnUrl=https://site-malicioso levaria o usuário para fora logo após autenticar.
 */
export function urlInternaSegura(url: string | null | undefined): string | null {
  if (!url || !url.startsWith('/') || url.startsWith('//') || url.includes('\\')) {
    return null;
  }
  return url;
}
