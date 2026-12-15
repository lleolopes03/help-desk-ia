package br.com.helpdesk.usuario.application;

import br.com.helpdesk.usuario.domain.Usuario;
import java.util.Optional;

public interface UsuarioRepository {

	Usuario salvar(Usuario usuario);

	Optional<Usuario> buscarPorEmail(String email);

	boolean existePorEmail(String email);
}
