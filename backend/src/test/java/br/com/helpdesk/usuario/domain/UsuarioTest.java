package br.com.helpdesk.usuario.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UsuarioTest {

	private static final Instant AGORA = Instant.parse("2026-03-01T10:00:00Z");

	@Test
	void deveGuardarEmailEmMinusculasESemEspacos() {
		Usuario usuario = Usuario.criar("  Maria  ", "  Maria@Empresa.COM ", "hash", Perfil.CLIENTE, AGORA);

		assertThat(usuario.getEmail()).isEqualTo("maria@empresa.com");
		assertThat(usuario.getNome()).isEqualTo("Maria");
		assertThat(usuario.getPerfil()).isEqualTo(Perfil.CLIENTE);
		assertThat(usuario.getSenhaHash()).isEqualTo("hash");
		assertThat(usuario.getCriadoEm()).isEqualTo(AGORA);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = "   ")
	void deveRecusarNomeVazio(String nome) {
		assertThatThrownBy(() -> Usuario.criar(nome, "a@b.com", "hash", Perfil.CLIENTE, AGORA))
				.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("nome");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = "   ")
	void deveRecusarEmailVazio(String email) {
		assertThatThrownBy(() -> Usuario.criar("Maria", email, "hash", Perfil.CLIENTE, AGORA))
				.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("email");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = "   ")
	void deveRecusarHashVazio(String hash) {
		assertThatThrownBy(() -> Usuario.criar("Maria", "a@b.com", hash, Perfil.CLIENTE, AGORA))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void deveRecusarPerfilEInstanteNulos() {
		assertThatThrownBy(() -> Usuario.criar("Maria", "a@b.com", "hash", null, AGORA))
				.isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> Usuario.criar("Maria", "a@b.com", "hash", Perfil.CLIENTE, null))
				.isInstanceOf(NullPointerException.class);
	}

	@Test
	void deveRecusarNomeEEmailMaioresQueOLimite() {
		assertThatThrownBy(() -> Usuario.criar("a".repeat(Usuario.NOME_TAMANHO_MAXIMO + 1), "a@b.com", "hash",
				Perfil.CLIENTE, AGORA)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> Usuario.criar("Maria", "a".repeat(Usuario.EMAIL_TAMANHO_MAXIMO + 1), "hash",
				Perfil.CLIENTE, AGORA)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void somenteAtendenteEAdminAtendemChamados() {
		assertThat(Perfil.CLIENTE.atendeChamados()).isFalse();
		assertThat(Perfil.ATENDENTE.atendeChamados()).isTrue();
		assertThat(Perfil.ADMIN.atendeChamados()).isTrue();
	}
}
