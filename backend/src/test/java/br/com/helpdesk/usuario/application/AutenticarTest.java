package br.com.helpdesk.usuario.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AutenticarTest {

	private static final TokenAcesso TOKEN = new TokenAcesso("jwt", Instant.parse("2026-03-01T11:00:00Z"));

	@Mock
	private UsuarioRepository repositorio;

	@Mock
	private HashDeSenha hashDeSenha;

	@Mock
	private EmissorDeToken emissorDeToken;

	private Autenticar autenticar;

	private final Usuario maria = Usuario.criar("Maria", "maria@empresa.com", "HASH", Perfil.CLIENTE,
			Instant.parse("2026-03-01T10:00:00Z"));

	@BeforeEach
	void montar() {
		autenticar = new Autenticar(repositorio, hashDeSenha, emissorDeToken);
	}

	@Test
	void deveEmitirTokenQuandoAsCredenciaisConferem() {
		when(repositorio.buscarPorEmail("maria@empresa.com")).thenReturn(Optional.of(maria));
		when(hashDeSenha.confere("senha-certa", "HASH")).thenReturn(true);
		when(emissorDeToken.emitir(maria)).thenReturn(TOKEN);

		assertThat(autenticar.executar("  Maria@Empresa.com ", "senha-certa")).isEqualTo(TOKEN);
	}

	@Test
	void deveRecusarSenhaErradaSemEmitirToken() {
		when(repositorio.buscarPorEmail("maria@empresa.com")).thenReturn(Optional.of(maria));
		when(hashDeSenha.confere("errada", "HASH")).thenReturn(false);

		assertThatThrownBy(() -> autenticar.executar("maria@empresa.com", "errada"))
				.isInstanceOf(CredenciaisInvalidasException.class);

		verify(emissorDeToken, never()).emitir(any());
	}

	@Test
	void deveResponderIgualParaEmailInexistente() {
		when(repositorio.buscarPorEmail("ninguem@empresa.com")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> autenticar.executar("ninguem@empresa.com", "qualquer"))
				.isInstanceOf(CredenciaisInvalidasException.class)
				.hasMessage(new CredenciaisInvalidasException().getMessage());
	}

	@Test
	void deveTratarEmailEmBrancoComoCredencialInvalida() {
		assertThatThrownBy(() -> autenticar.executar("  ", "qualquer"))
				.isInstanceOf(CredenciaisInvalidasException.class);

		verify(repositorio, never()).buscarPorEmail(any());
	}
}
