/**
 * Em desenvolvimento, encaminha as chamadas de API para o backend (evita CORS: o navegador vê uma origem só).
 *
 * Os caminhos da API coincidem com rotas da própria SPA (/chamados, /usuarios/novo). Por isso, uma
 * navegação do navegador (Accept: text/html, como num F5) NÃO vai para o backend: volta para o index.html.
 */
const BACKEND = 'http://localhost:8080';

function ehNavegacaoDoNavegador(requisicao) {
  return (requisicao.headers.accept || '').includes('text/html');
}

const rota = { target: BACKEND, secure: false, bypass: (req) => (ehNavegacaoDoNavegador(req) ? '/index.html' : undefined) };

module.exports = {
  '/auth': rota,
  '/chamados': rota,
  '/usuarios': rota,
};
