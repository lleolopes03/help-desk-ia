package br.com.helpdesk.usuario.infrastructure;

import br.com.helpdesk.shared.config.JwtClaims;
import br.com.helpdesk.shared.config.JwtProperties;
import br.com.helpdesk.usuario.application.EmissorDeToken;
import br.com.helpdesk.usuario.application.TokenAcesso;
import br.com.helpdesk.usuario.domain.Usuario;
import java.time.Clock;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
class EmissorDeTokenJwt implements EmissorDeToken {

	private final JwtEncoder codificador;
	private final JwtProperties propriedades;
	private final Clock relogio;

	EmissorDeTokenJwt(JwtEncoder codificador, JwtProperties propriedades, Clock relogio) {
		this.codificador = codificador;
		this.propriedades = propriedades;
		this.relogio = relogio;
	}

	@Override
	public TokenAcesso emitir(Usuario usuario) {
		Instant emitidoEm = relogio.instant();
		Instant expiraEm = emitidoEm.plus(propriedades.expiracao());
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(String.valueOf(usuario.getId()))
				.issuedAt(emitidoEm)
				.expiresAt(expiraEm)
				.claim(JwtClaims.PERFIL, usuario.getPerfil().name())
				.build();
		JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = codificador.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
		return new TokenAcesso(token, expiraEm);
	}
}
