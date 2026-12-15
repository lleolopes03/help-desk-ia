package br.com.helpdesk.usuario.application;

import br.com.helpdesk.usuario.domain.Usuario;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Autenticar {

	private final UsuarioRepository repositorio;
	private final HashDeSenha hashDeSenha;
	private final EmissorDeToken emissorDeToken;

	public Autenticar(UsuarioRepository repositorio, HashDeSenha hashDeSenha, EmissorDeToken emissorDeToken) {
		this.repositorio = repositorio;
		this.hashDeSenha = hashDeSenha;
		this.emissorDeToken = emissorDeToken;
	}

	@Transactional(readOnly = true)
	public TokenAcesso executar(String email, String senha) {
		Usuario usuario = buscarPorEmail(email)
				.filter(candidato -> hashDeSenha.confere(senha, candidato.getSenhaHash()))
				.orElseThrow(CredenciaisInvalidasException::new);
		return emissorDeToken.emitir(usuario);
	}

	private Optional<Usuario> buscarPorEmail(String email) {
		try {
			return repositorio.buscarPorEmail(Usuario.normalizarEmail(email));
		}
		catch (IllegalArgumentException emailInvalido) {
			return Optional.empty();
		}
	}
}
