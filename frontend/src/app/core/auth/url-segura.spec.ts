import { urlInternaSegura } from './url-segura';

describe('urlInternaSegura', () => {
  it('aceita caminhos internos, com query string', () => {
    expect(urlInternaSegura('/chamados/5')).toBe('/chamados/5');
    expect(urlInternaSegura('/chamados?status=ABERTO')).toBe('/chamados?status=ABERTO');
  });

  it.each(['https://site-malicioso.com', '//site-malicioso.com', '/\\site-malicioso.com', 'chamados', '', null, undefined])(
    'recusa %s',
    (url) => {
      expect(urlInternaSegura(url)).toBeNull();
    },
  );
});
