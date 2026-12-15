package br.com.helpdesk.usuario.application;

import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CadastrarUsuario {

	public static final int SENHA_TAMANHO_MINIMO = 8;
	/** Limite do BCrypt: o que passa de 72 bytes seria ignorado em silêncio. */
	public static final int SENHA_BYTES_MAXIMO = 72;

	public record Comando(String nome, String email, String senha, Perfil perfil) {
	}

	private final UsuarioRepository repositorio;
	private final HashDeSenha hashDeSenha;
	private final Clock relogio;

	public CadastrarUsuario(UsuarioRepository repositorio, HashDeSenha hashDeSenha, Clock relogio) {
		this.repositorio = repositorio;
		this.hashDeSenha = hashDeSenha;
		this.relogio = relogio;
	}

	@Transactional
	public Usuario executar(Comando comando) {
		validarSenha(comando.senha());
		String email = Usuario.normalizarEmail(comando.email());
		if (repositorio.existePorEmail(email)) {
			throw new EmailJaCadastradoException();
		}
		Usuario usuario = Usuario.criar(comando.nome(), email, hashDeSenha.gerar(comando.senha()),
				comando.perfil(), relogio.instant());
		return repositorio.salvar(usuario);
	}

	private static void validarSenha(String senha) {
		if (senha == null || senha.length() < SENHA_TAMANHO_MINIMO) {
			throw new IllegalArgumentException("senha deve ter ao menos " + SENHA_TAMANHO_MINIMO + " caracteres");
		}
		if (senha.getBytes(StandardCharsets.UTF_8).length > SENHA_BYTES_MAXIMO) {
			throw new IllegalArgumentException("senha excede " + SENHA_BYTES_MAXIMO + " bytes");
		}
	}
}
