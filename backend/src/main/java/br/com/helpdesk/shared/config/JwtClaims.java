package br.com.helpdesk.shared.config;

/** Nomes das claims próprias do nosso token. O id do usuário vai na claim padrão {@code sub}. */
public final class JwtClaims {

	public static final String PERFIL = "perfil";

	private JwtClaims() {
	}
}
