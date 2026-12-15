package br.com.helpdesk.chamado.api;

import br.com.helpdesk.chamado.application.Acesso;
import br.com.helpdesk.shared.config.JwtClaims;
import br.com.helpdesk.usuario.domain.Perfil;
import org.springframework.security.oauth2.jwt.Jwt;

/** Converte o token já validado pelo Spring Security no {@link Acesso} que os casos de uso entendem. */
final class AcessoJwt {

	private AcessoJwt() {
	}

	static Acesso de(Jwt jwt) {
		Perfil perfil = Perfil.valueOf(jwt.getClaimAsString(JwtClaims.PERFIL));
		return new Acesso(Long.valueOf(jwt.getSubject()), perfil.atendeChamados());
	}
}
