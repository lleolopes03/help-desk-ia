package br.com.helpdesk.usuario.infrastructure;

import br.com.helpdesk.usuario.application.UsuarioRepository;
import br.com.helpdesk.usuario.domain.Usuario;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class UsuarioRepositoryJpa implements UsuarioRepository {

	private final UsuarioJpaRepository jpa;

	UsuarioRepositoryJpa(UsuarioJpaRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public Usuario salvar(Usuario usuario) {
		return jpa.save(usuario);
	}

	@Override
	public Optional<Usuario> buscarPorEmail(String email) {
		return jpa.findByEmail(email);
	}

	@Override
	public boolean existePorEmail(String email) {
		return jpa.existsByEmail(email);
	}
}
