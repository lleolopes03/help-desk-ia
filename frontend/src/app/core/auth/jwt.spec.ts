import { criarJwt, segundosDaquiA } from '../../testing/ajudantes';
import { decodificarJwt } from './jwt';

describe('decodificarJwt', () => {
  it('extrai id, perfil e expiração em milissegundos', () => {
    const exp = segundosDaquiA(600);

    const payload = decodificarJwt(criarJwt({ sub: '42', perfil: 'ATENDENTE', exp }));

    expect(payload).toEqual({ usuarioId: 42, perfil: 'ATENDENTE', expiraEm: exp * 1000 });
  });

  it('devolve nulo para texto que não é um JWT', () => {
    expect(decodificarJwt('isto-nao-e-jwt')).toBeNull();
    expect(decodificarJwt('a.b')).toBeNull();
    expect(decodificarJwt('a.%%%.c')).toBeNull();
  });

  it('recusa perfil desconhecido', () => {
    expect(decodificarJwt(criarJwt({ perfil: 'SUPERUSUARIO' }))).toBeNull();
  });

  it('recusa payload sem id numérico', () => {
    expect(decodificarJwt(criarJwt({ sub: 'abc' }))).toBeNull();
  });
});
