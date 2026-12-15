package br.com.helpdesk.usuario.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.helpdesk.usuario.domain.Perfil;
import br.com.helpdesk.usuario.domain.Usuario;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CadastrarUsuarioTest {

	private static final Instant AGORA = Instant.parse("2026-03-01T10:00:00Z");

	@Mock
	private UsuarioRepository repositorio;

	@Mock
	private HashDeSenha hashDeSenha;

	private CadastrarUsuario cadastrar;

	@BeforeEach
	void montar() {
		cadastrar = new CadastrarUsuario(repositorio, hashDeSenha, Clock.fixed(AGORA, ZoneOffset.UTC));
	}

	@Test
	void deveSalvarOHashENuncaASenhaPura() {
		when(hashDeSenha.gerar("senha-segura")).thenReturn("HASH-BCRYPT");
		when(repositorio.salvar(any(Usuario.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

		Usuario salvo = cadastrar.executar(
				new CadastrarUsuario.Comando("Maria", "Maria@Empresa.com", "senha-segura", Perfil.CLIENTE));

		assertThat(salvo.getSenhaHash()).isEqualTo("HASH-BCRYPT").isNotEqualTo("senha-segura");
		assertThat(salvo.getEmail()).isEqualTo("maria@empresa.com");
		assertThat(salvo.getPerfil()).isEqualTo(Perfil.CLIENTE);
		assertThat(salvo.getCriadoEm()).isEqualTo(AGORA);
	}

	@Test
	void deveCriarUsuarioComOPerfilPedidoPeloChamador() {
		when(hashDeSenha.gerar("senha-segura")).thenReturn("HASH");
		when(repositorio.salvar(any(Usuario.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

		Usuario salvo = cadastrar.executar(
				new CadastrarUsuario.Comando("Joao", "joao@empresa.com", "senha-segura", Perfil.ATENDENTE));

		assertThat(salvo.getPerfil()).isEqualTo(Perfil.ATENDENTE);
	}

	@Test
	void deveRecusarEmailJaCadastradoIgnorandoMaiusculas() {
		when(repositorio.existePorEmail("maria@empresa.com")).thenReturn(true);

		assertThatThrownBy(() -> cadastrar.executar(
				new CadastrarUsuario.Comando("Maria", "MARIA@empresa.com", "senha-segura", Perfil.CLIENTE)))
				.isInstanceOf(EmailJaCadastradoException.class);

		verify(repositorio, never()).salvar(any());
	}

	@Test
	void deveRecusarSenhaCurta() {
		assertThatThrownBy(() -> cadastrar.executar(
				new CadastrarUsuario.Comando("Maria", "maria@empresa.com", "curta", Perfil.CLIENTE)))
				.isInstanceOf(IllegalArgumentException.class);

		verify(repositorio, never()).salvar(any());
	}

	@Test
	void deveRecusarSenhaQueExcedeOLimiteDoBCrypt() {
		String longa = "a".repeat(CadastrarUsuario.SENHA_BYTES_MAXIMO + 1);

		assertThatThrownBy(() -> cadastrar.executar(
				new CadastrarUsuario.Comando("Maria", "maria@empresa.com", longa, Perfil.CLIENTE)))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void deveContarBytesEnaoCaracteresNoLimiteDaSenha() {
		// 37 caracteres de 2 bytes = 74 bytes: passa de 72 mesmo com menos de 72 caracteres.
		String acentuada = "é".repeat(37);

		assertThatThrownBy(() -> cadastrar.executar(
				new CadastrarUsuario.Comando("Maria", "maria@empresa.com", acentuada, Perfil.CLIENTE)))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
