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

	@Mock
	private ChamadoRepository repositorio;

	@InjectMocks
	private DetalharChamado detalharChamado;

	@Test
	void deveRetornarOChamadoEncontrado() {
		Chamado chamado = Chamado.abrir("t", "d", CategoriaChamado.DUVIDA, Urgencia.BAIXA, Instant.now());
		when(repositorio.buscarPorId(1L)).thenReturn(Optional.of(chamado));

		assertThat(detalharChamado.executar(1L)).isSameAs(chamado);
	}

	@Test
	void deveFalharQuandoNaoExiste() {
		when(repositorio.buscarPorId(2L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> detalharChamado.executar(2L)).isInstanceOf(ChamadoNaoEncontradoException.class);
	}
}
