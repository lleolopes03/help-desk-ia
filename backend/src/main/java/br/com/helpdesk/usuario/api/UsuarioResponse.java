package br.com.helpdesk.usuario.api;

import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import java.time.Instant;

/** Nunca inclui a senha nem o hash. */
public record UsuarioResponse(Long id, String nome, String email, Perfil perfil, Instant criadoEm) {

	static UsuarioResponse de(Usuario usuario) {
		return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPerfil(),
				usuario.getCriadoEm());
	}
}
