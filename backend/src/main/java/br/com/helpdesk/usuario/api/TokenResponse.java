package br.com.helpdesk.usuario.api;

import br.com.helpdesk.usuario.application.TokenAcesso;
import java.time.Instant;

public record TokenResponse(String token, String tipo, Instant expiraEm) {

	private static final String TIPO_BEARER = "Bearer";

	static TokenResponse de(TokenAcesso acesso) {
		return new TokenResponse(acesso.valor(), TIPO_BEARER, acesso.expiraEm());
	}
}
