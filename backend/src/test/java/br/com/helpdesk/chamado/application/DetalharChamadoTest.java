package br.com.helpdesk.chamado.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import br.com.helpdesk.chamado.domain.CategoriaChamado;
import br.com.helpdesk.chamado.domain.Chamado;
import br.com.helpdesk.chamado.domain.Urgencia;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DetalharChamadoTest {

	private static final Long DONO = 10L;
	private static final Long OUTRO_CLIENTE = 20L;

	@Mock
	private ChamadoRepository repositorio;

	@InjectMocks
	private DetalharChamado detalharChamado;

	private Chamado chamadoDoDono() {
		return Chamado.abrir("t", "d", CategoriaChamado.DUVIDA, Urgencia.BAIXA, DONO, Instant.now());
	}

	@Test
	void donoDoChamadoDeveVerOProprioChamado() {
		Chamado chamado = chamadoDoDono();
		when(repositorio.buscarPorId(1L)).thenReturn(Optional.of(chamado));

		assertThat(detalharChamado.executar(new Acesso(DONO, false), 1L)).isSameAs(chamado);
	}

	@Test
	void clienteNaoDeveVerChamadoDeOutroClienteERecebeNaoEncontrado() {
		when(repositorio.buscarPorId(1L)).thenReturn(Optional.of(chamadoDoDono()));

		assertThatThrownBy(() -> detalharChamado.executar(new Acesso(OUTRO_CLIENTE, false), 1L))
				.isInstanceOf(ChamadoNaoEncontradoException.class);
	}

	@Test
	void quemVeTodosDeveVerChamadoDeQualquerCliente() {
		Chamado chamado = chamadoDoDono();
		when(repositorio.buscarPorId(1L)).thenReturn(Optional.of(chamado));

		assertThat(detalharChamado.executar(new Acesso(99L, true), 1L)).isSameAs(chamado);
	}

	@Test
	void deveFalharQuandoNaoExiste() {
		when(repositorio.buscarPorId(2L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> detalharChamado.executar(new Acesso(DONO, true), 2L))
				.isInstanceOf(ChamadoNaoEncontradoException.class);
	}
}
